package ra.edu.project.controller;

import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.entity.Medicine;
import ra.edu.project.service.MedicineService;
import ra.edu.project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listMedicines(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "") String search,
                                Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        var medicines = medicineService.getMedicinesPage(search, PageRequest.of(page, 10));
        model.addAttribute("medicines", medicines);
        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        return "admin/medicines";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        model.addAttribute("medicine", new Medicine());
        return "admin/medicine-form";
    }

    @PostMapping("/add")
    public String addMedicine(@ModelAttribute Medicine medicine, RedirectAttributes redirectAttributes) {
        try {
            medicineService.saveMedicine(medicine);
            redirectAttributes.addFlashAttribute("success", "Thêm thuốc thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/medicines";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        UserResponse currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        Medicine medicine = medicineService.getMedicineById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));
        model.addAttribute("medicine", medicine);
        return "admin/medicine-form";
    }

    @PostMapping("/edit/{id}")
    public String updateMedicine(@PathVariable Long id, @ModelAttribute Medicine medicine,
                                 RedirectAttributes redirectAttributes) {
        try {
            medicineService.updateMedicine(id, medicine);
            redirectAttributes.addFlashAttribute("success", "Cập nhật thuốc thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/medicines";
    }

    @GetMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            medicineService.deleteMedicine(id);
            redirectAttributes.addFlashAttribute("success", "Xóa thuốc thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/medicines";
    }
}