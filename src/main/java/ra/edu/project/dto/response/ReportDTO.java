package ra.edu.project.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ReportDTO {

    // Thống kê tổng quan
    private long totalUsers;
    private long totalDoctors;
    private long totalPatients;
    private long totalAppointments;
    private long completedAppointments;
    private long pendingAppointments;
    private long cancelledAppointments;

    // Doanh thu
    private BigDecimal totalRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal yearlyRevenue;

    // Dữ liệu cho biểu đồ
    private Map<String, BigDecimal> revenueByMonth;
    private Map<String, Long> appointmentsByMonth;
    private List<DoctorStatDTO> topDoctors;
    private Map<String, Long> patientsBySpecialty;

    // Getters and Setters
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalDoctors() { return totalDoctors; }
    public void setTotalDoctors(long totalDoctors) { this.totalDoctors = totalDoctors; }

    public long getTotalPatients() { return totalPatients; }
    public void setTotalPatients(long totalPatients) { this.totalPatients = totalPatients; }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }

    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }

    public long getCancelledAppointments() { return cancelledAppointments; }
    public void setCancelledAppointments(long cancelledAppointments) { this.cancelledAppointments = cancelledAppointments; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public BigDecimal getYearlyRevenue() { return yearlyRevenue; }
    public void setYearlyRevenue(BigDecimal yearlyRevenue) { this.yearlyRevenue = yearlyRevenue; }

    public Map<String, BigDecimal> getRevenueByMonth() { return revenueByMonth; }
    public void setRevenueByMonth(Map<String, BigDecimal> revenueByMonth) { this.revenueByMonth = revenueByMonth; }

    public Map<String, Long> getAppointmentsByMonth() { return appointmentsByMonth; }
    public void setAppointmentsByMonth(Map<String, Long> appointmentsByMonth) { this.appointmentsByMonth = appointmentsByMonth; }

    public List<DoctorStatDTO> getTopDoctors() { return topDoctors; }
    public void setTopDoctors(List<DoctorStatDTO> topDoctors) { this.topDoctors = topDoctors; }

    public Map<String, Long> getPatientsBySpecialty() { return patientsBySpecialty; }
    public void setPatientsBySpecialty(Map<String, Long> patientsBySpecialty) { this.patientsBySpecialty = patientsBySpecialty; }

    // Inner class cho thống kê bác sĩ
    public static class DoctorStatDTO {
        private String doctorName;
        private long completedCount;
        private BigDecimal totalRevenue;

        public String getDoctorName() { return doctorName; }
        public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
        public long getCompletedCount() { return completedCount; }
        public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    }
}