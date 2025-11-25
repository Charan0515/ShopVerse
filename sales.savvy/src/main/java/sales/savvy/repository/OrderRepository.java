package sales.savvy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sales.savvy.entity.Order;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUserUsername(String username); // Your User entity must have "username" field
}
