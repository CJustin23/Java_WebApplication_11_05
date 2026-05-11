package ra.edu.project.service;

import ra.edu.project.dto.response.PrescriptionResponse;
import java.util.List;

public interface PrescriptionService {
    List<PrescriptionResponse> getPendingPrescriptions();
    List<PrescriptionResponse> getPrescriptionsByPatient(Long patientId);
    void dispensePrescription(Long prescriptionId, Long adminId);
}