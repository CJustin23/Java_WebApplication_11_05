package ra.edu.project.repository;

import ra.edu.project.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUser_UserId(Long userId);
    Optional<UserProfile> findByUser_Username(String username);
    boolean existsByUser_UserId(Long userId);
}