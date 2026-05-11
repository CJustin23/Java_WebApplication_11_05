package ra.edu.project.service;

import ra.edu.project.dto.request.LoginRequest;
import ra.edu.project.dto.request.ProfileUpdateRequest;
import ra.edu.project.dto.request.RegisterRequest;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    UserResponse register(RegisterRequest request);
    User authenticate(LoginRequest request);
    UserResponse getCurrentUser();
    UserResponse updateProfile(ProfileUpdateRequest request);
    UserResponse getUserById(Long userId);
    UserResponse getUserByUsername(String username);
    boolean changePassword(String oldPassword, String newPassword);
    void logout();
}
