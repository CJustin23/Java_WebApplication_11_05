package ra.edu.project.controller;

import ra.edu.project.dto.request.DiagnosisRequest;
import ra.edu.project.entity.Appointment;
import ra.edu.project.entity.Doctor;
import ra.edu.project.entity.Medicine;
import ra.edu.project.repository.DoctorRepository;
import ra.edu.project.service.AppointmentService;
import ra.edu.project.service.MedicalService;
import ra.edu.project.service.MedicineService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/doctor")
public class ExaminationController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private MedicalService medicalService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping("/examination/{appointmentId}")
    public String showExaminationForm(@PathVariable Long appointmentId, Model model) {
        System.out.println("=== HIỂN THỊ FORM KHÁM CHO APPOINTMENT ID: " + appointmentId);

        Appointment appointment = appointmentService.getAppointmentById(appointmentId);
        List<Medicine> medicines = medicineService.getAllMedicines();

        model.addAttribute("appointment", appointment);
        model.addAttribute("medicines", medicines);
        model.addAttribute("diagnosisRequest", new DiagnosisRequest());
        return "doctor/examination";
    }

    @PostMapping("/examination/save")
    public String saveExamination(@ModelAttribute DiagnosisRequest request,
                                  RedirectAttributes redirectAttributes) {
        System.out.println("=== LƯU KẾT QUẢ KHÁM ===");
        System.out.println("AppointmentId: " + request.getAppointmentId());

        try {
            Long doctorId = getCurrentDoctorId();
            medicalService.createMedicalRecord(request, doctorId);
            redirectAttributes.addFlashAttribute("success", "✅ Lưu kết quả khám bệnh thành công!");
            System.out.println("✅ Lưu thành công, chuyển hướng về waiting-list");
        } catch (RuntimeException e) {
            System.out.println("❌ Lỗi: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/waiting-list";
    }

    private Long getCurrentDoctorId() {
        String username = userService.getCurrentUser().getUsername();
        Doctor doctor = doctorRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin bác sĩ"));
        System.out.println("🔍 Doctor ID hiện tại: " + doctor.getDoctorId());
        return doctor.getDoctorId();
    }
}