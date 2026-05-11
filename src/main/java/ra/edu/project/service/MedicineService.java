package ra.edu.project.service;

import ra.edu.project.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface MedicineService {
    List<Medicine> getAllMedicines();
    Page<Medicine> getMedicinesPage(String search, Pageable pageable);
    Optional<Medicine> getMedicineById(Long id);
    Medicine saveMedicine(Medicine medicine);
    Medicine updateMedicine(Long id, Medicine medicine);
    void deleteMedicine(Long id);
    boolean deductStock(Long medicineId, Integer quantity);
    boolean addStock(Long medicineId, Integer quantity);
}