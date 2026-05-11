package ra.edu.project.service;

import ra.edu.project.dto.response.ReportDTO;

public interface ReportService {
    ReportDTO getDashboardStats();
    ReportDTO getRevenueReport(int year, int month);
}