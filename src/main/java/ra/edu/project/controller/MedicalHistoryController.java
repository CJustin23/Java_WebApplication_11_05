package ra.edu.project.controller;

import ra.edu.project.dto.response.MedicalHistoryResponse;
import ra.edu.project.service.MedicalService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/patient")
public class MedicalHistoryController {

    @Autowired
    private MedicalService medicalService;

    @Autowired
    private UserService userService;

    @GetMapping("/medical-history")
    public String viewMedicalHistory(Model model) {
        Long patientId = userService.getCurrentUser().getUserId();
        List<MedicalHistoryResponse> history = medicalService.getPatientMedicalHistory(patientId);
        model.addAttribute("history", history);
        return "patient/medical-history";
    }
}