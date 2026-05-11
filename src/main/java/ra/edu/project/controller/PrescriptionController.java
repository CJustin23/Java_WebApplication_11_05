package ra.edu.project.controller;

import ra.edu.project.dto.response.PrescriptionResponse;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.service.PrescriptionService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private UserService userService;

    @GetMapping("/admin/prescriptions")
    public String viewPendingPrescriptions(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        List<PrescriptionResponse> prescriptions = prescriptionService.getPendingPrescriptions();
        model.addAttribute("prescriptions", prescriptions);
        return "admin/prescriptions";
    }

    @PostMapping("/admin/dispense/{prescriptionId}")
    public String dispensePrescription(@PathVariable Long prescriptionId,
                                       RedirectAttributes redirectAttributes) {
        try {
            Long adminId = userService.getCurrentUser().getUserId();
            prescriptionService.dispensePrescription(prescriptionId, adminId);
            redirectAttributes.addFlashAttribute("success", "Xác nhận cấp phát thuốc thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/prescriptions";
    }

    @GetMapping("/patient/prescriptions")
    public String viewMyPrescriptions(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        Long patientId = currentUser.getUserId();
        List<PrescriptionResponse> prescriptions = prescriptionService.getPrescriptionsByPatient(patientId);
        model.addAttribute("prescriptions", prescriptions);
        return "patient/prescriptions";
    }
}