package ra.edu.project.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ra.edu.project.dto.request.DiagnosisRequest;
import ra.edu.project.dto.response.MedicalHistoryResponse;
import ra.edu.project.entity.*;
import ra.edu.project.repository.*;
import ra.edu.project.service.MedicalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MedicalServiceImpl implements MedicalService {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionDetailRepository prescriptionDetailRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MedicalRecord createMedicalRecord(DiagnosisRequest request, Long doctorId) {
        System.out.println("=== BẮT ĐẦU KHÁM BỆNH ===");
        System.out.println("AppointmentId: " + request.getAppointmentId());

        // 1. Lấy lịch hẹn
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn"));

        System.out.println("Lịch hẹn tìm thấy - Status hiện tại: " + appointment.getStatus());

        // 2. Tạo hồ sơ bệnh án
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setAppointment(appointment);
        medicalRecord.setPatient(appointment.getPatient());
        medicalRecord.setDoctor(appointment.getDoctor());
        medicalRecord.setDiagnosis(request.getDiagnosis());
        medicalRecord.setSymptoms(request.getSymptoms());
        medicalRecord.setClinicalNotes(request.getClinicalNotes());
        medicalRecord.setVitalSigns(request.getVitalSigns());
        medicalRecord.setTreatmentPlan(request.getTreatmentPlan());

        MedicalRecord savedRecord = medicalRecordRepository.save(medicalRecord);
        System.out.println("✅ Đã tạo hồ sơ bệnh án: " + savedRecord.getRecordCode());

        // 3. ✅ QUAN TRỌNG: Cập nhật trạng thái lịch hẹn thành COMPLETED
        appointment.setStatus(Appointment.Status.COMPLETED);
        appointmentRepository.save(appointment);
        System.out.println("✅ Đã cập nhật lịch hẹn ID " + appointment.getAppointmentId() + " thành COMPLETED");

        // 4. Xử lý đơn thuốc (nếu có)
        if (request.getPrescriptions() != null && !request.getPrescriptions().isEmpty()) {
            try {
                List<DiagnosisRequest.PrescriptionItem> prescriptionItems = objectMapper.readValue(
                        request.getPrescriptions(),
                        new TypeReference<List<DiagnosisRequest.PrescriptionItem>>() {}
                );

                System.out.println("Số lượng thuốc trong đơn: " + prescriptionItems.size());

                // 4a. Kiểm tra tồn kho
                for (DiagnosisRequest.PrescriptionItem item : prescriptionItems) {
                    Medicine medicine = medicineRepository.findById(item.getMedicineId())
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc: " + item.getMedicineId()));

                    System.out.println("Kiểm tra tồn kho: " + medicine.getMedicineName() +
                            " - Cần: " + item.getQuantity() + ", Có: " + medicine.getStockQuantity());

                    if (medicine.getStockQuantity() < item.getQuantity()) {
                        throw new RuntimeException("Không đủ số lượng thuốc: " + medicine.getMedicineName() +
                                " (Cần: " + item.getQuantity() + ", Tồn: " + medicine.getStockQuantity() + ")");
                    }
                }

                // 4b. Tạo đơn thuốc
                Prescription prescription = new Prescription();
                prescription.setMedicalRecord(savedRecord);
                prescription.setPatient(appointment.getPatient());
                prescription.setDoctor(appointment.getDoctor());
                prescription.setStatus(Prescription.PrescriptionStatus.PENDING);
                prescription.setNotes("Đơn thuốc chờ cấp phát");
                prescription.setPrescribedDate(LocalDateTime.now());

                BigDecimal totalAmount = BigDecimal.ZERO;
                Prescription savedPrescription = prescriptionRepository.save(prescription);
                System.out.println("✅ Đã tạo đơn thuốc: " + savedPrescription.getPrescriptionCode());

                // 4c. Tạo chi tiết đơn thuốc và TRỪ TỒN KHO NGAY
                for (DiagnosisRequest.PrescriptionItem item : prescriptionItems) {
                    Medicine medicine = medicineRepository.findById(item.getMedicineId())
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc: " + item.getMedicineId()));

                    // Trừ tồn kho
                    int newStock = medicine.getStockQuantity() - item.getQuantity();
                    medicine.setStockQuantity(newStock);
                    medicineRepository.save(medicine);
                    System.out.println("✅ Đã trừ tồn kho: " + medicine.getMedicineName() +
                            " - Còn lại: " + newStock);

                    PrescriptionDetail detail = new PrescriptionDetail();
                    detail.setPrescription(savedPrescription);
                    detail.setMedicine(medicine);
                    detail.setQuantity(item.getQuantity());
                    detail.setDosageInstruction(item.getDosageInstruction());
                    detail.setFrequency(item.getFrequency());
                    detail.setDurationDays(item.getDurationDays());
                    detail.setNotes("Đã cấp phát");
                    detail.setUnitPrice(medicine.getPrice());
                    detail.setTotalPrice(medicine.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    detail.setDispensedQuantity(item.getQuantity());

                    prescriptionDetailRepository.save(detail);
                    totalAmount = totalAmount.add(detail.getTotalPrice());
                }

                // 4d. Cập nhật tổng tiền và trạng thái đơn thuốc thành DISPENSED
                savedPrescription.setTotalAmount(totalAmount);
                savedPrescription.setStatus(Prescription.PrescriptionStatus.DISPENSED);
                savedPrescription.setDispensedDate(LocalDateTime.now());
                prescriptionRepository.save(savedPrescription);
                System.out.println("✅ Đã cập nhật đơn thuốc thành DISPENSED");

            } catch (Exception e) {
                System.out.println("❌ Lỗi: " + e.getMessage());
                throw new RuntimeException("Lỗi xử lý đơn thuốc: " + e.getMessage());
            }
        }

        System.out.println("=== KẾT THÚC KHÁM BỆNH ===");
        return savedRecord;
    }

    @Override
    public List<MedicalHistoryResponse> getPatientMedicalHistory(Long patientId) {
        List<MedicalRecord> records = medicalRecordRepository.findByPatient_UserIdOrderByCreatedAtDesc(patientId);
        System.out.println("📋 Lịch sử khám bệnh của patient " + patientId + ": " + records.size() + " bản ghi");
        return records.stream().map(this::convertToHistoryResponse).collect(Collectors.toList());
    }

    @Override
    public List<MedicalRecord> getDoctorMedicalHistory(Long doctorId) {
        List<MedicalRecord> records = medicalRecordRepository.findByDoctor_DoctorIdOrderByCreatedAtDesc(doctorId);
        System.out.println("📋 Lịch sử khám bệnh của doctor " + doctorId + ": " + records.size() + " bản ghi");
        return records;
    }

    private MedicalHistoryResponse convertToHistoryResponse(MedicalRecord record) {
        MedicalHistoryResponse response = new MedicalHistoryResponse();
        response.setRecordId(record.getRecordId());
        response.setRecordCode(record.getRecordCode());
        response.setDoctorName(record.getDoctor().getUser().getProfile().getFullName());
        response.setSpecialtyName(record.getAppointment().getSpecialty().getSpecialtyName());
        response.setAppointmentDate(record.getAppointment().getAppointmentDate());
        response.setDiagnosis(record.getDiagnosis());
        response.setSymptoms(record.getSymptoms());
        response.setTreatmentPlan(record.getTreatmentPlan());
        response.setCreatedAt(record.getCreatedAt());

        if (record.getPrescription() != null && record.getPrescription().getDetails() != null) {
            List<MedicalHistoryResponse.PrescriptionInfo> prescriptions =
                    record.getPrescription().getDetails().stream().map(detail -> {
                        MedicalHistoryResponse.PrescriptionInfo info = new MedicalHistoryResponse.PrescriptionInfo();
                        info.setMedicineName(detail.getMedicine().getMedicineName());
                        info.setQuantity(detail.getQuantity());
                        info.setDosageInstruction(detail.getDosageInstruction());
                        info.setFrequency(detail.getFrequency());
                        info.setDurationDays(detail.getDurationDays());
                        return info;
                    }).collect(Collectors.toList());
            response.setPrescriptions(prescriptions);
        }

        return response;
    }
}