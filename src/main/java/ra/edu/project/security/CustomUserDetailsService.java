package ra.edu.project.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ra.edu.project.entity.User;
import ra.edu.project.repository.UserRepository;

@Service
@Primary
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("========== LOAD USER ==========");
        System.out.println("Username nhận được: " + username);

        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            System.out.println("Không tìm thấy theo username, thử tìm theo email...");
            user = userRepository.findByEmail(username).orElse(null);
        }

        if (user == null) {
            System.out.println("❌ KHÔNG TÌM THẤY USER!");
            throw new UsernameNotFoundException("User not found: " + username);
        }

        System.out.println("✅ Tìm thấy user: " + user.getUsername());
        System.out.println("📧 Email: " + user.getEmail());
        System.out.println("🔐 Password hash trong DB: " + user.getPasswordHash());
        System.out.println("👔 Role: " + user.getRole());
        System.out.println("=================================");

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}