package ra.edu.project.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class MedicalHistoryResponse {
    private Long recordId;
    private String recordCode;
    private String doctorName;
    private String specialtyName;
    private LocalDate appointmentDate;
    private String diagnosis;
    private String symptoms;
    private String treatmentPlan;
    private List<PrescriptionInfo> prescriptions;
    private LocalDateTime createdAt;

    public static class PrescriptionInfo {
        private String medicineName;
        private Integer quantity;
        private String dosageInstruction;
        private String frequency;
        private Integer durationDays;

        public String getMedicineName() { return medicineName; }
        public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getDosageInstruction() { return dosageInstruction; }
        public void setDosageInstruction(String dosageInstruction) { this.dosageInstruction = dosageInstruction; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public Integer getDurationDays() { return durationDays; }
        public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
    }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    public String getRecordCode() { return recordCode; }
    public void setRecordCode(String recordCode) { this.recordCode = recordCode; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
    public String getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }
    public List<PrescriptionInfo> getPrescriptions() { return prescriptions; }
    public void setPrescriptions(List<PrescriptionInfo> prescriptions) { this.prescriptions = prescriptions; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}