package ra.edu.project.repository;

import ra.edu.project.entity.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {
    Optional<Specialty> findBySpecialtyCode(String specialtyCode);
    List<Specialty> findByIsActiveTrue();
}