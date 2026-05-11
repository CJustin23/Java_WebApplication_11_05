package ra.edu.project.controller;

import ra.edu.project.dto.request.AppointmentRequest;
import ra.edu.project.dto.response.AppointmentResponse;
import ra.edu.project.dto.response.DoctorDto;
import ra.edu.project.dto.response.UserResponse;  // ✅ THÊM DÒNG NÀY
import ra.edu.project.entity.Doctor;
import ra.edu.project.entity.Specialty;
import ra.edu.project.service.AppointmentService;
import ra.edu.project.service.DoctorService;
import ra.edu.project.service.SpecialtyService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private SpecialtyService specialtyService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private UserService userService;

    // ==================== CORE-05: Đặt lịch khám ====================

    @GetMapping("/patient/book-appointment")
    public String showBookingForm(Model model) {
        List<Specialty> specialties = specialtyService.getAllSpecialties();
        model.addAttribute("specialties", specialties);
        model.addAttribute("appointmentRequest", new AppointmentRequest());
        return "patient/book-appointment";
    }

    @PostMapping("/patient/book-appointment")
    public String bookAppointment(@ModelAttribute AppointmentRequest request,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long patientId = userService.getCurrentUser().getUserId();
            appointmentService.bookAppointment(patientId, request);
            redirectAttributes.addFlashAttribute("success", "Đặt lịch khám thành công!");
            return "redirect:/patient/my-appointments";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/patient/book-appointment";
        }
    }

    // ==================== CORE-09: Xem và hủy lịch ====================

    @GetMapping("/patient/my-appointments")
    public String viewMyAppointments(Model model) {
        try {
            UserResponse currentUser = userService.getCurrentUser();  // ✅ Giờ đã có import
            Long patientId = currentUser.getUserId();
            List<AppointmentResponse> appointments = appointmentService.getPatientAppointments(patientId);
            model.addAttribute("appointments", appointments);
            model.addAttribute("user", currentUser);
            return "patient/my-appointments";
        } catch (RuntimeException e) {
            return "redirect:/login";
        }
    }

    @PostMapping("/patient/cancel-appointment/{id}")
    public String cancelAppointment(@PathVariable Long id,
                                    @RequestParam String reason,
                                    RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelAppointment(id, reason);
            redirectAttributes.addFlashAttribute("success", "Hủy lịch khám thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/my-appointments";
    }

    // ==================== API hỗ trợ AJAX ====================

    @GetMapping("/api/doctors-by-specialty")
    @ResponseBody
    public List<DoctorDto> getDoctorsBySpecialty(@RequestParam Long specialtyId) {
        List<Doctor> doctors = doctorService.getDoctorsBySpecialty(specialtyId);
        return doctors.stream().map(this::convertToDoctorDto).collect(Collectors.toList());
    }

    private DoctorDto convertToDoctorDto(Doctor doctor) {
        DoctorDto dto = new DoctorDto();
        dto.setDoctorId(doctor.getDoctorId());
        dto.setConsultationFee(doctor.getConsultationFee());
        if (doctor.getUser() != null && doctor.getUser().getProfile() != null) {
            dto.setDoctorName(doctor.getUser().getProfile().getFullName());
        }
        return dto;
    }

    @GetMapping("/api/check-slot")
    @ResponseBody
    public boolean checkSlotAvailability(@RequestParam Long doctorId,
                                         @RequestParam String date,
                                         @RequestParam String time) {
        LocalDate localDate = LocalDate.parse(date);
        LocalTime localTime = LocalTime.parse(time);
        return appointmentService.isSlotAvailable(doctorId, localDate, localTime);
    }
}