package ra.edu.project.service;

import ra.edu.project.entity.Specialty;
import java.util.List;

public interface SpecialtyService {
    List<Specialty> getAllSpecialties();
    Specialty getSpecialtyById(Long id);
}