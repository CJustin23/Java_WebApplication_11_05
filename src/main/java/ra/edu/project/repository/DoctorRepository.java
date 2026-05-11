package ra.edu.project.repository;

import ra.edu.project.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUser_UserId(Long userId);
    List<Doctor> findBySpecialty_SpecialtyIdAndIsAvailableTrue(Long specialtyId);
    List<Doctor> findByIsAvailableTrue();

    @Query("SELECT d FROM Doctor d WHERE d.user.username = :username")
    Optional<Doctor> findByUsername(@Param("username") String username);
}