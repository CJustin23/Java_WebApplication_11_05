package ra.edu.project.service;

import ra.edu.project.entity.Doctor;
import java.util.List;

public interface DoctorService {
    List<Doctor> getAllDoctors();
    List<Doctor> getDoctorsBySpecialty(Long specialtyId);
    Doctor getDoctorById(Long id);
}