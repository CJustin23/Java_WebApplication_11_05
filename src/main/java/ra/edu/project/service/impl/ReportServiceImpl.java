package ra.edu.project.service.impl;

import ra.edu.project.dto.response.ReportDTO;
import ra.edu.project.entity.Appointment;
import ra.edu.project.repository.AppointmentRepository;
import ra.edu.project.repository.PrescriptionRepository;
import ra.edu.project.repository.UserRepository;
import ra.edu.project.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Override
    public ReportDTO getDashboardStats() {
        ReportDTO report = new ReportDTO();

        // 1. Thống kê người dùng
        report.setTotalUsers(userRepository.count());
        report.setTotalDoctors(userRepository.countDoctors());
        report.setTotalPatients(userRepository.countPatients());

        // 2. Thống kê lịch hẹn
        List<Appointment> allAppointments = appointmentRepository.findAll();
        report.setTotalAppointments(allAppointments.size());

        long completed = allAppointments.stream().filter(a -> a.getStatus().name().equals("COMPLETED")).count();
        long cancelled = allAppointments.stream().filter(a -> a.getStatus().name().equals("CANCELLED")).count();
        long pending = allAppointments.stream().filter(a -> a.getStatus().name().equals("CONFIRMED")).count();

        report.setCompletedAppointments(completed);
        report.setCancelledAppointments(cancelled);
        report.setPendingAppointments(pending);

        // 3. Thống kê doanh thu
        BigDecimal totalRevenue = prescriptionRepository.getTotalRevenue();
        report.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);

        List<Object[]> revenueData = prescriptionRepository.getRevenueByMonth();
        Map<String, BigDecimal> revenueByMonth = new LinkedHashMap<>();
        Map<String, BigDecimal> revenueLookup = new HashMap<>();

        for (Object[] row : revenueData) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal revenue = row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO;
            String key = String.format("%04d-%02d", year, month);
            revenueLookup.put(key, revenue);
        }

        int currentYear = java.time.LocalDate.now().getYear();
        String[] monthNames = {"Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
                              "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"};
        for (int month = 1; month <= 12; month++) {
            String key = String.format("%04d-%02d", currentYear, month);
            BigDecimal revenue = revenueLookup.getOrDefault(key, BigDecimal.ZERO);
            revenueByMonth.put(monthNames[month - 1], revenue);
        }
        report.setRevenueByMonth(revenueByMonth);

        // 4. Lịch hẹn theo tháng (12 tháng gần nhất)
        Map<String, Long> appointmentsByMonth = new LinkedHashMap<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 11; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.MONTH, -i);
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH) + 1;
            String key = year + "-" + (month < 10 ? "0" + month : month);

            final int targetYear = year;
            final int targetMonth = month;
            long count = allAppointments.stream()
                    .filter(a -> a.getCreatedAt().getYear() == targetYear &&
                            a.getCreatedAt().getMonthValue() == targetMonth)
                    .count();
            appointmentsByMonth.put(key, count);
        }
        report.setAppointmentsByMonth(appointmentsByMonth);

        // 5. Top 5 bác sĩ
        List<Object[]> topDoctorsResult = appointmentRepository.findTopDoctorsByCompletedAppointments(5);
        List<ReportDTO.DoctorStatDTO> topDoctors = new ArrayList<>();
        for (Object[] row : topDoctorsResult) {
            ReportDTO.DoctorStatDTO dto = new ReportDTO.DoctorStatDTO();
            dto.setDoctorName((String) row[1]);
            dto.setCompletedCount(((Number) row[2]).longValue());
            topDoctors.add(dto);
        }
        report.setTopDoctors(topDoctors);

        // 6. Bệnh nhân theo chuyên khoa
        List<Object[]> patientsBySpecialtyResult = appointmentRepository.countPatientsBySpecialty();
        Map<String, Long> patientsBySpecialty = new LinkedHashMap<>();
        for (Object[] row : patientsBySpecialtyResult) {
            patientsBySpecialty.put((String) row[0], ((Number) row[1]).longValue());
        }
        report.setPatientsBySpecialty(patientsBySpecialty);

        return report;
    }

    @Override
    public ReportDTO getRevenueReport(int year, int month) {
        ReportDTO report = new ReportDTO();

        List<Object[]> revenueData = prescriptionRepository.getRevenueByMonth();

        for (Object[] row : revenueData) {
            int y = ((Number) row[0]).intValue();
            int m = ((Number) row[1]).intValue();
            BigDecimal revenue = (BigDecimal) row[2];

            if (y == year && m == month) {
                report.setMonthlyRevenue(revenue);
            }
            if (y == year) {
                if (report.getYearlyRevenue() == null) {
                    report.setYearlyRevenue(revenue);
                } else {
                    report.setYearlyRevenue(report.getYearlyRevenue().add(revenue));
                }
            }
        }

        if (report.getMonthlyRevenue() == null) report.setMonthlyRevenue(BigDecimal.ZERO);
        if (report.getYearlyRevenue() == null) report.setYearlyRevenue(BigDecimal.ZERO);

        return report;
    }
}