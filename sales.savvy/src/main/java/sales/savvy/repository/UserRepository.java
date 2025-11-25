package sales.savvy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sales.savvy.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by username (for login & signup validation)
    Optional<User> findByUsername(String username);

    // Check if username already exists
    boolean existsByUsername(String username);
}
