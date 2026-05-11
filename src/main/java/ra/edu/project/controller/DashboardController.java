package ra.edu.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ra.edu.project.dto.response.ReportDTO;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.entity.Appointment;
import ra.edu.project.entity.Doctor;
import ra.edu.project.entity.MedicalRecord;
import ra.edu.project.repository.DoctorRepository;
import ra.edu.project.repository.MedicalRecordRepository;
import ra.edu.project.service.AppointmentService;
import ra.edu.project.service.ReportService;
import ra.edu.project.service.UserService;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    // ==================== ADMIN ====================
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        ReportDTO stats = reportService.getDashboardStats();
        model.addAttribute("stats", stats);

        return "admin-dashboard";
    }

    // ==================== DOCTOR ====================
    @GetMapping("/doctor/dashboard")
    public String doctorDashboard(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "doctor-dashboard";
    }

    @GetMapping("/doctor/waiting-list")
    public String doctorWaitingList(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        Doctor doctor = doctorRepository.findByUser_UserId(currentUser.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin bác sĩ"));

        List<Appointment> appointments = appointmentService.getDoctorAppointments(doctor.getDoctorId());
        model.addAttribute("appointments", appointments);

        return "doctor/waiting-list";
    }

    @GetMapping("/doctor/medical-history")
    public String doctorMedicalHistory(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        // Lấy thông tin bác sĩ
        Doctor doctor = doctorRepository.findByUser_UserId(currentUser.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin bác sĩ"));

        // Lấy lịch sử khám bệnh của bác sĩ
        List<MedicalRecord> history = medicalRecordRepository.findByDoctor_DoctorIdOrderByCreatedAtDesc(doctor.getDoctorId());

        model.addAttribute("history", history);

        return "doctor/medical-history";
    }

    @GetMapping("/doctor/profile")
    public String doctorProfile(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "doctor/profile";
    }

    @GetMapping("/doctor/schedule")
    public String doctorSchedule(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "doctor/schedule";
    }

    @GetMapping("/doctor/prescriptions")
    public String doctorPrescriptions(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "doctor/prescriptions";
    }

    @GetMapping("/doctor/statistics")
    public String doctorStatistics(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "doctor/statistics";
    }

    // ==================== PATIENT ====================
    @GetMapping("/patient/dashboard")
    public String patientDashboard(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        return "patient-dashboard";
    }
}