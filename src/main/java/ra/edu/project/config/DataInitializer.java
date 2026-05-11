package ra.edu.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ra.edu.project.entity.User;
import ra.edu.project.entity.UserProfile;
import ra.edu.project.entity.Role;
import ra.edu.project.repository.UserProfileRepository;
import ra.edu.project.repository.UserRepository;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Tạo Admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@healthcare.com");
            admin.setPasswordHash(passwordEncoder.encode("123456"));
            admin.setRole(Role.ADMIN);
            admin.setIsActive(true);
            userRepository.save(admin);

            UserProfile adminProfile = new UserProfile();
            adminProfile.setUser(admin);
            adminProfile.setFullName("System Admin");
            adminProfile.setPhone("0987654321");
            userProfileRepository.save(adminProfile);
        }

        // Tạo Doctor
        if (!userRepository.existsByUsername("doctor.nguyen")) {
            User doctor = new User();
            doctor.setUsername("doctor.nguyen");
            doctor.setEmail("nguyen.van@hospital.com");
            doctor.setPasswordHash(passwordEncoder.encode("123456"));
            doctor.setRole(Role.DOCTOR);
            doctor.setIsActive(true);
            userRepository.save(doctor);

            UserProfile doctorProfile = new UserProfile();
            doctorProfile.setUser(doctor);
            doctorProfile.setFullName("Hà Doãn Quân");
            doctorProfile.setPhone("0901234567");
            userProfileRepository.save(doctorProfile);
        }

        // Tạo Patient
        if (!userRepository.existsByUsername("patient.hung")) {
            User patient = new User();
            patient.setUsername("patient.hung");
            patient.setEmail("hung.nguyen@email.com");
            patient.setPasswordHash(passwordEncoder.encode("123456"));
            patient.setRole(Role.PATIENT);
            patient.setIsActive(true);
            userRepository.save(patient);

            UserProfile patientProfile = new UserProfile();
            patientProfile.setUser(patient);
            patientProfile.setFullName("Bảng Trọng Tú");
            patientProfile.setPhone("0912345678");
            userProfileRepository.save(patientProfile);
        }
    }
}