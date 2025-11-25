package sales.savvy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sales.savvy.dto.LoginData;
import sales.savvy.entity.User;
import sales.savvy.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImplementation implements UserService {

    @Autowired
    UserRepository repo;

    // ✅ Signup
    @Override
    public String addUser(User user) {

        if (repo.existsByUsername(user.getUsername())) {
            return "Username already exists";
        }

        repo.save(user);
        return "User created Successfully";
    }

    // ✅ Get user by username
    @Override
    public User getUser(String username) {
        return repo.findByUsername(username).orElse(null);
    }

    // ✅ Login Validation
    @Override
    public String validateUser(LoginData data) {

        User u = getUser(data.getUsername());

        if (u == null) {
            return "Invalid";
        }

        if (data.getPassword().equals(u.getPassword())) {
            return u.getRole().equals("admin") ? "admin" : "customer";
        }

        return "Invalid";
    }

    // ✅ For Admin User Management (View all users)
    @Override
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    // ✅ NEW: Get user by ID
    @Override
    public User getUserById(Long id) {
        Optional<User> optionalUser = repo.findById(id);

        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }

        return null;
    }

    // ✅ UPDATED: Delete user by ID
    @Override
    public boolean deleteUser(Long id) {

        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }

        return false;
    }

    // ✅ NEW: Update user role (admin/customer)
    @Override
    public boolean updateUserRole(Long id, String role) {

        Optional<User> optionalUser = repo.findById(id);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setRole(role);
            repo.save(user);
            return true;
        }

        return false;
    }
}
