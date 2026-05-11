package ra.edu.project.service;

import ra.edu.project.dto.request.DiagnosisRequest;
import ra.edu.project.dto.response.MedicalHistoryResponse;
import ra.edu.project.entity.MedicalRecord;
import java.util.List;

public interface MedicalService {
    MedicalRecord createMedicalRecord(DiagnosisRequest request, Long doctorId);
    List<MedicalHistoryResponse> getPatientMedicalHistory(Long patientId);
    List<MedicalRecord> getDoctorMedicalHistory(Long doctorId);
}