package ra.edu.project.repository;

import ra.edu.project.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    // Cho bệnh nhân: lấy lịch sử khám của mình
    List<MedicalRecord> findByPatient_UserIdOrderByCreatedAtDesc(Long patientId);

    // ✅ Cho bác sĩ: lấy lịch sử khám của bác sĩ đó
    List<MedicalRecord> findByDoctor_DoctorIdOrderByCreatedAtDesc(Long doctorId);
}