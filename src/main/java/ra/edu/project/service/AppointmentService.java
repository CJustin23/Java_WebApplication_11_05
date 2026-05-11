package ra.edu.project.service;

import ra.edu.project.dto.request.AppointmentRequest;
import ra.edu.project.dto.response.AppointmentResponse;
import ra.edu.project.entity.Appointment;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentService {
    Appointment bookAppointment(Long patientId, AppointmentRequest request);
    List<AppointmentResponse> getPatientAppointments(Long patientId);
    List<Appointment> getDoctorAppointments(Long doctorId);
    boolean cancelAppointment(Long appointmentId, String reason);
    Appointment getAppointmentById(Long id);
    boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time);
    Appointment updateAppointmentStatus(Long appointmentId, String status);
}