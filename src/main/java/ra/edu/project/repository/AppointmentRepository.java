package ra.edu.project.repository;

import ra.edu.project.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Lấy lịch hẹn của bệnh nhân
    List<Appointment> findByPatient_UserIdOrderByAppointmentDateDescAppointmentTimeDesc(Long patientId);

    // ✅ Lấy lịch hẹn của bác sĩ theo trạng thái
    List<Appointment> findByDoctor_DoctorIdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
            Long doctorId, Appointment.Status status);

    // Kiểm tra xung đột lịch
    @Query("SELECT a FROM Appointment a WHERE a.doctor.doctorId = :doctorId " +
            "AND a.appointmentDate = :date AND a.appointmentTime = :time " +
            "AND a.status != 'CANCELLED' AND a.status != 'NO_SHOW'")
    Optional<Appointment> findConflictingAppointment(@Param("doctorId") Long doctorId,
                                                     @Param("date") LocalDate date,
                                                     @Param("time") LocalTime time);

    // ✅ Cập nhật trạng thái lịch hẹn
    @Modifying
    @Transactional
    @Query("UPDATE Appointment a SET a.status = :status WHERE a.appointmentId = :appointmentId")
    int updateAppointmentStatus(@Param("appointmentId") Long appointmentId,
                                @Param("status") Appointment.Status status);
    // ✅ THỐNG KÊ: Đếm số lượng lịch hẹn theo tháng
    @Query("SELECT YEAR(a.appointmentDate) as year, MONTH(a.appointmentDate) as month, COUNT(a) as count " +
            "FROM Appointment a " +
            "WHERE a.status = 'COMPLETED' " +
            "GROUP BY YEAR(a.appointmentDate), MONTH(a.appointmentDate) " +
            "ORDER BY year DESC, month DESC")
    List<Object[]> countCompletedAppointmentsByMonth();

    // ✅ THỐNG KÊ: Top bác sĩ có nhiều ca khám nhất
    @Query("SELECT d.doctorId, d.user.profile.fullName, COUNT(a) as total " +
            "FROM Appointment a JOIN a.doctor d " +
            "WHERE a.status = 'COMPLETED' " +
            "GROUP BY d.doctorId, d.user.profile.fullName " +
            "ORDER BY total DESC")
    List<Object[]> findTopDoctorsByCompletedAppointments(@Param("limit") int limit);

    // ✅ THỐNG KÊ: Số lượng bệnh nhân theo chuyên khoa
    @Query("SELECT s.specialtyName, COUNT(DISTINCT a.patient.userId) " +
            "FROM Appointment a JOIN a.specialty s " +
            "WHERE a.status = 'COMPLETED' " +
            "GROUP BY s.specialtyId, s.specialtyName")
    List<Object[]> countPatientsBySpecialty();
}