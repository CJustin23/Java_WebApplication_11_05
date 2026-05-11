package ra.edu.project.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PrescriptionResponse {
    private Long prescriptionId;
    private String prescriptionCode;
    private String patientName;
    private String doctorName;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime prescribedDate;
    private LocalDateTime dispensedDate;
    private List<PrescriptionDetail> details;

    public static class PrescriptionDetail {
        private String medicineName;
        private String medicineCode;
        private Integer quantity;
        private String dosageInstruction;
        private String frequency;
        private Integer durationDays;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;

        public String getMedicineName() { return medicineName; }
        public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
        public String getMedicineCode() { return medicineCode; }
        public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getDosageInstruction() { return dosageInstruction; }
        public void setDosageInstruction(String dosageInstruction) { this.dosageInstruction = dosageInstruction; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public Integer getDurationDays() { return durationDays; }
        public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    }

    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }
    public String getPrescriptionCode() { return prescriptionCode; }
    public void setPrescriptionCode(String prescriptionCode) { this.prescriptionCode = prescriptionCode; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public LocalDateTime getPrescribedDate() { return prescribedDate; }
    public void setPrescribedDate(LocalDateTime prescribedDate) { this.prescribedDate = prescribedDate; }
    public LocalDateTime getDispensedDate() { return dispensedDate; }
    public void setDispensedDate(LocalDateTime dispensedDate) { this.dispensedDate = dispensedDate; }
    public List<PrescriptionDetail> getDetails() { return details; }
    public void setDetails(List<PrescriptionDetail> details) { this.details = details; }
}