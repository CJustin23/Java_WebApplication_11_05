package ra.edu.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ra.edu.project.dto.request.ProfileUpdateRequest;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.service.UserService;

@Controller
public class ProfileController {

    @Autowired
    private UserService userService;

    @GetMapping("/patient/profile")
    public String viewProfile(Model model) {
        try {
            UserResponse user = userService.getCurrentUser();
            model.addAttribute("user", user);
            model.addAttribute("profileUpdateRequest", new ProfileUpdateRequest());
            return "patient/profile";
        } catch (RuntimeException e) {
            return "redirect:/login";
        }
    }

    @PostMapping("/patient/profile/update")
    public String updateProfile(ProfileUpdateRequest request, Model model) {
        try {
            userService.updateProfile(request);
            return "redirect:/patient/profile?success=true";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "profile";
        }
    }

    @PostMapping("/patient/profile/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Model model) {
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("passwordError", "Mật khẩu xác nhận không khớp");
            return "profile";
        }
        try {
            userService.changePassword(oldPassword, newPassword);
            return "redirect:/patient/profile?passwordChanged=true";
        } catch (RuntimeException e) {
            model.addAttribute("passwordError", e.getMessage());
            return "profile";
        }
    }
}