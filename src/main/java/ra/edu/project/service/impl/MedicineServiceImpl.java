package ra.edu.project.service.impl;

import ra.edu.project.entity.Medicine;
import ra.edu.project.repository.MedicineRepository;
import ra.edu.project.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MedicineServiceImpl implements MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Override
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findByIsActiveTrue();
    }

    @Override
    public Page<Medicine> getMedicinesPage(String search, Pageable pageable) {
        if (search != null && !search.isEmpty()) {
            return medicineRepository.searchActiveMedicines(search, pageable);
        }
        return medicineRepository.findActiveMedicines(pageable);
    }

    @Override
    public Optional<Medicine> getMedicineById(Long id) {
        return medicineRepository.findById(id);
    }

    @Override
    public Medicine saveMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    @Override
    public Medicine updateMedicine(Long id, Medicine medicine) {
        Medicine existing = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));
        existing.setMedicineName(medicine.getMedicineName());
        existing.setUnit(medicine.getUnit());
        existing.setPrice(medicine.getPrice());
        existing.setStockQuantity(medicine.getStockQuantity());
        existing.setMinimumStock(medicine.getMinimumStock());
        existing.setRequiresPrescription(medicine.getRequiresPrescription());
        existing.setDescription(medicine.getDescription());
        existing.setIsActive(medicine.getIsActive());
        return medicineRepository.save(existing);
    }

    @Override
    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));
        medicine.setIsActive(false);
        medicineRepository.save(medicine);
    }

    @Override
    public boolean deductStock(Long medicineId, Integer quantity) {
        return medicineRepository.deductStock(medicineId, quantity) > 0;
    }

    @Override
    public boolean addStock(Long medicineId, Integer quantity) {
        return medicineRepository.addStock(medicineId, quantity) > 0;
    }
}