package ra.edu.project.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.project.dto.request.LoginRequest;
import ra.edu.project.dto.request.ProfileUpdateRequest;
import ra.edu.project.dto.request.RegisterRequest;
import ra.edu.project.dto.response.UserResponse;
import ra.edu.project.entity.User;
import ra.edu.project.entity.UserProfile;
import ra.edu.project.entity.Role;
import ra.edu.project.repository.UserProfileRepository;
import ra.edu.project.repository.UserRepository;
import ra.edu.project.service.UserService;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional
public class UserServiceImpl implements UserService {  // ✅ ĐÃ BỎ implements UserDetailsService

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được đăng ký");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);
        user.setIsActive(true);

        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        profile.setFullName(request.getFullName());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());

        userProfileRepository.save(profile);

        return convertToUserResponse(savedUser);
    }

    @Override
    public User authenticate(LoginRequest request) {
        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new RuntimeException("Sai tên đăng nhập hoặc mật khẩu"));

        if (!user.getIsActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Sai tên đăng nhập hoặc mật khẩu");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }

    @Override
    public UserResponse getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            throw new RuntimeException("Chưa đăng nhập");
        }

        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        return convertToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(ProfileUpdateRequest request) {
        User currentUser = getCurrentUserEntity();

        UserProfile profile = currentUser.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(currentUser);
        }

        if (request.getFullName() != null && !request.getFullName().isEmpty()) {
            profile.setFullName(request.getFullName());
        }
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            profile.setPhone(request.getPhone());
        }
        if (request.getAddress() != null && !request.getAddress().isEmpty()) {
            profile.setAddress(request.getAddress());
        }
        if (request.getIdentityNumber() != null && !request.getIdentityNumber().isEmpty()) {
            profile.setIdentityNumber(request.getIdentityNumber());
        }
        if (request.getEmergencyContactName() != null && !request.getEmergencyContactName().isEmpty()) {
            profile.setEmergencyContactName(request.getEmergencyContactName());
        }
        if (request.getEmergencyContactPhone() != null && !request.getEmergencyContactPhone().isEmpty()) {
            profile.setEmergencyContactPhone(request.getEmergencyContactPhone());
        }

        if (request.getDateOfBirth() != null && !request.getDateOfBirth().isEmpty()) {
            try {
                LocalDate dob = LocalDate.parse(request.getDateOfBirth());
                profile.setDateOfBirth(dob);
            } catch (Exception e) {}
        }

        if (request.getGender() != null && !request.getGender().isEmpty()) {
            try {
                profile.setGender(UserProfile.Gender.valueOf(request.getGender()));
            } catch (Exception e) {}
        }

        userProfileRepository.save(profile);
        return convertToUserResponse(currentUser);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return convertToUserResponse(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return convertToUserResponse(user);
    }

    @Override
    @Transactional
    public boolean changePassword(String oldPassword, String newPassword) {
        User currentUser = getCurrentUserEntity();

        if (!passwordEncoder.matches(oldPassword, currentUser.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu cũ không đúng");
        }

        currentUser.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(currentUser);
        return true;
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }

    // ✅ ĐÃ XÓA method loadUserByUsername

    private User getCurrentUserEntity() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setUserId(user.getUserId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        response.setIsActive(user.getIsActive());

        if (user.getProfile() != null) {
            response.setFullName(user.getProfile().getFullName());
            response.setPhone(user.getProfile().getPhone());
            response.setAddress(user.getProfile().getAddress());
            response.setDateOfBirth(user.getProfile().getDateOfBirth());
            if (user.getProfile().getGender() != null) {
                response.setGender(user.getProfile().getGender().name());
            }
            response.setIdentityNumber(user.getProfile().getIdentityNumber());
            response.setEmergencyContactName(user.getProfile().getEmergencyContactName());
            response.setEmergencyContactPhone(user.getProfile().getEmergencyContactPhone());
            response.setAvatarUrl(user.getProfile().getAvatarUrl());
        }
        return response;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return null;
    }
}