package sales.savvy.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import sales.savvy.dto.LoginData;
import sales.savvy.entity.User;
import sales.savvy.service.UserService;

@CrossOrigin("*")
@RestController
public class UserController {
	
	@Autowired
	UserService service;
	
	// ✅ Signup API
	@PostMapping("/signUp")
	public String signUp(@RequestBody User user) {
		String username = user.getUsername();
		User u = service.getUser(username);
		
		if (u != null) {
			return "Username already exists";
		} else {
			service.addUser(user);
			return "User created Successfully";
		}
	}
	
	// ✅ Signin API
	@PostMapping("/signIn")
	public String signIn(@RequestBody LoginData data) {
		return service.validateUser(data);
	}

	// ✅ Admin: Get All Users
	@GetMapping("/admin/users")
	public List<User> getAllUsers() {
		return service.getAllUsers();
	}

	// ✅ Admin: Get Single User by ID
	@GetMapping("/admin/user/{id}")
	public User getUserById(@PathVariable Long id) {
		return service.getUserById(id);
	}

	// ✅ Admin: Delete User
	@DeleteMapping("/admin/user/{id}")
	public String deleteUser(@PathVariable Long id) {
		boolean deleted = service.deleteUser(id);

		if (deleted) {
			return "User Deleted Successfully";
		} else {
			return "User Not Found";
		}
	}

	// ✅ Admin: Update User Role
	@PutMapping("/admin/user/{id}/role/{role}")
	public String updateUserRole(@PathVariable Long id, @PathVariable String role) {
		boolean updated = service.updateUserRole(id, role);

		if (updated) {
			return "Role Updated Successfully";
		} else {
			return "User Not Found";
		}
	}
}
