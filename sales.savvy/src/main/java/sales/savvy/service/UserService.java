package sales.savvy.service;

import sales.savvy.dto.LoginData;
import sales.savvy.entity.User;

import java.util.List;

public interface UserService {

	String addUser(User user);

	User getUser(String username);

	String validateUser(LoginData data);

	List<User> getAllUsers();

	User getUserById(Long id);

	boolean deleteUser(Long id);

	boolean updateUserRole(Long id, String role);
}
