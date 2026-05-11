package ra.edu.project.repository;

import ra.edu.project.entity.Prescription;
import ra.edu.project.entity.Prescription.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByStatus(PrescriptionStatus status);
    List<Prescription> findByPatient_UserId(Long patientId);
    List<Prescription> findByDoctor_DoctorId(Long doctorId);

    @Modifying
    @Transactional
    @Query("UPDATE Prescription p SET p.status = 'DISPENSED', p.dispensedDate = CURRENT_TIMESTAMP, p.dispensedBy.userId = :dispensedBy WHERE p.prescriptionId = :prescriptionId")
    int updateToDispensed(@Param("prescriptionId") Long prescriptionId, @Param("dispensedBy") Long dispensedBy);
    // ✅ THỐNG KÊ: Tổng doanh thu theo tháng
    @Query("SELECT YEAR(p.dispensedDate) as year, MONTH(p.dispensedDate) as month, SUM(p.totalAmount) as revenue " +
            "FROM Prescription p " +
            "WHERE p.status = 'DISPENSED' AND p.dispensedDate IS NOT NULL " +
            "GROUP BY YEAR(p.dispensedDate), MONTH(p.dispensedDate) " +
            "ORDER BY year DESC, month DESC")
    List<Object[]> getRevenueByMonth();

    // ✅ THỐNG KÊ: Doanh thu theo bác sĩ
    @Query("SELECT d.user.profile.fullName, SUM(p.totalAmount) " +
            "FROM Prescription p JOIN p.doctor d " +
            "WHERE p.status = 'DISPENSED' " +
            "GROUP BY d.doctorId, d.user.profile.fullName " +
            "ORDER BY SUM(p.totalAmount) DESC")
    List<Object[]> getRevenueByDoctor();

    // ✅ THỐNG KÊ: Tổng doanh thu
    @Query("SELECT COALESCE(SUM(p.totalAmount), 0) FROM Prescription p WHERE p.status = 'DISPENSED'")
    BigDecimal getTotalRevenue();
}