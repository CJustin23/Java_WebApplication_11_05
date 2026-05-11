package ra.edu.project.service.impl;

import ra.edu.project.dto.response.PrescriptionResponse;
import ra.edu.project.entity.Medicine;
import ra.edu.project.entity.Prescription;
import ra.edu.project.entity.Prescription.PrescriptionStatus;
import ra.edu.project.entity.PrescriptionDetail;
import ra.edu.project.repository.MedicineRepository;
import ra.edu.project.repository.PrescriptionDetailRepository;
import ra.edu.project.repository.PrescriptionRepository;
import ra.edu.project.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionDetailRepository prescriptionDetailRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Override
    public List<PrescriptionResponse> getPendingPrescriptions() {
        List<Prescription> prescriptions = prescriptionRepository.findByStatus(PrescriptionStatus.PENDING);
        return prescriptions.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    public List<PrescriptionResponse> getPrescriptionsByPatient(Long patientId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatient_UserId(patientId);
        return prescriptions.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    // ❌ XÓA method này hoặc bỏ @Override
    // @Override
    public List<PrescriptionResponse> getPrescriptionsByDoctor(Long doctorId) {
        List<Prescription> prescriptions = prescriptionRepository.findByDoctor_DoctorId(doctorId);
        return prescriptions.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dispensePrescription(Long prescriptionId, Long adminId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc"));

        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new RuntimeException("Đơn thuốc đã được xử lý");
        }

        List<PrescriptionDetail> details = prescriptionDetailRepository.findByPrescription_PrescriptionId(prescriptionId);

        // Kiểm tra tồn kho lần cuối
        for (PrescriptionDetail detail : details) {
            Medicine medicine = medicineRepository.findById(detail.getMedicine().getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc: " + detail.getMedicine().getMedicineId()));

            if (medicine.getStockQuantity() < detail.getQuantity()) {
                throw new RuntimeException("Không đủ tồn kho cho thuốc: " + medicine.getMedicineName() +
                        " (Cần: " + detail.getQuantity() + ", Còn: " + medicine.getStockQuantity() + ")");
            }
        }

        // Trừ tồn kho
        for (PrescriptionDetail detail : details) {
            Medicine medicine = medicineRepository.findById(detail.getMedicine().getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));

            int newStock = medicine.getStockQuantity() - detail.getQuantity();
            medicine.setStockQuantity(newStock);
            medicineRepository.save(medicine);

            detail.setDispensedQuantity(detail.getQuantity());
            prescriptionDetailRepository.save(detail);
        }

        // Cập nhật trạng thái đơn thuốc
        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescription.setDispensedDate(java.time.LocalDateTime.now());
        prescription.setNotes("Đã cấp phát bởi Admin ID: " + adminId);
        prescriptionRepository.save(prescription);
    }

    private PrescriptionResponse convertToResponse(Prescription prescription) {
        PrescriptionResponse response = new PrescriptionResponse();
        response.setPrescriptionId(prescription.getPrescriptionId());
        response.setPrescriptionCode(prescription.getPrescriptionCode());
        response.setPatientName(prescription.getPatient().getProfile().getFullName());
        response.setDoctorName(prescription.getDoctor().getUser().getProfile().getFullName());
        response.setStatus(prescription.getStatus().name());
        response.setTotalAmount(prescription.getTotalAmount());
        response.setPrescribedDate(prescription.getPrescribedDate());
        response.setDispensedDate(prescription.getDispensedDate());

        if (prescription.getDetails() != null) {
            List<PrescriptionResponse.PrescriptionDetail> details =
                    prescription.getDetails().stream().map(detail -> {
                        PrescriptionResponse.PrescriptionDetail dto = new PrescriptionResponse.PrescriptionDetail();
                        dto.setMedicineName(detail.getMedicine().getMedicineName());
                        dto.setMedicineCode(detail.getMedicine().getMedicineCode());
                        dto.setQuantity(detail.getQuantity());
                        dto.setDosageInstruction(detail.getDosageInstruction());
                        dto.setFrequency(detail.getFrequency());
                        dto.setDurationDays(detail.getDurationDays());
                        dto.setUnitPrice(detail.getUnitPrice());
                        dto.setTotalPrice(detail.getTotalPrice());
                        return dto;
                    }).collect(Collectors.toList());
            response.setDetails(details);
        }

        return response;
    }
}