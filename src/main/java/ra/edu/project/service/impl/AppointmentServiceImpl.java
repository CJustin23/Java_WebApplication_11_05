package ra.edu.project.service.impl;

import ra.edu.project.dto.request.AppointmentRequest;
import ra.edu.project.dto.response.AppointmentResponse;
import ra.edu.project.entity.*;
import ra.edu.project.repository.*;
import ra.edu.project.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Override
    public Appointment bookAppointment(Long patientId, AppointmentRequest request) {
        if (!isSlotAvailable(request.getDoctorId(), request.getAppointmentDate(), request.getAppointmentTime())) {
            throw new RuntimeException("Khung giờ này đã được đặt. Vui lòng chọn khung giờ khác.");
        }

        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Không thể đặt lịch trong quá khứ");
        }

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân"));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ"));
        Specialty specialty = specialtyRepository.findById(request.getSpecialtyId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên khoa"));

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setSpecialty(specialty);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setSymptoms(request.getSymptoms());
        appointment.setReason(request.getReason());
        appointment.setNotes(request.getNotes());
        appointment.setStatus(Appointment.Status.CONFIRMED);

        return appointmentRepository.save(appointment);
    }

    @Override
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        List<Appointment> appointments = appointmentRepository.findByPatient_UserIdOrderByAppointmentDateDescAppointmentTimeDesc(patientId);
        return appointments.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    public List<Appointment> getDoctorAppointments(Long doctorId) {
        // ✅ CHỈ LẤY LỊCH HẸN CÓ TRẠNG THÁI CONFIRMED (CHƯA KHÁM)
        List<Appointment> appointments = appointmentRepository.findByDoctor_DoctorIdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
                doctorId, Appointment.Status.CONFIRMED);
        System.out.println("🔍 Bác sĩ ID " + doctorId + " có " + appointments.size() + " lịch hẹn chờ khám");
        return appointments;
    }

    @Override
    public boolean cancelAppointment(Long appointmentId, String reason) {
        Appointment appointment = getAppointmentById(appointmentId);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(), appointment.getAppointmentTime());

        if (appointmentDateTime.isBefore(now.plusHours(24))) {
            throw new RuntimeException("Chỉ có thể hủy lịch trước 24 giờ so với giờ khám");
        }

        if (appointment.getStatus() == Appointment.Status.COMPLETED) {
            throw new RuntimeException("Không thể hủy lịch đã hoàn thành");
        }

        appointment.setStatus(Appointment.Status.CANCELLED);
        appointment.setCancellationReason(reason);
        appointment.setCancelledAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return true;
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn"));
    }

    @Override
    public boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        return appointmentRepository.findConflictingAppointment(doctorId, date, time).isEmpty();
    }

    @Override
    public Appointment updateAppointmentStatus(Long appointmentId, String status) {
        Appointment appointment = getAppointmentById(appointmentId);
        appointment.setStatus(Appointment.Status.valueOf(status));
        return appointmentRepository.save(appointment);
    }

    private AppointmentResponse convertToResponse(Appointment appointment) {
        AppointmentResponse response = new AppointmentResponse();
        response.setAppointmentId(appointment.getAppointmentId());
        response.setAppointmentCode(appointment.getAppointmentCode());
        response.setPatientName(appointment.getPatient().getProfile().getFullName());
        response.setDoctorName(appointment.getDoctor().getUser().getProfile().getFullName());
        response.setSpecialtyName(appointment.getSpecialty().getSpecialtyName());
        response.setAppointmentDate(appointment.getAppointmentDate());
        response.setAppointmentTime(appointment.getAppointmentTime());
        response.setStatus(appointment.getStatus().name());
        response.setSymptoms(appointment.getSymptoms());
        response.setReason(appointment.getReason());
        response.setCreatedAt(appointment.getCreatedAt());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(), appointment.getAppointmentTime());
        response.setCanCancel(appointmentDateTime.isAfter(now.plusHours(24)) &&
                appointment.getStatus() != Appointment.Status.COMPLETED);

        return response;
    }
}