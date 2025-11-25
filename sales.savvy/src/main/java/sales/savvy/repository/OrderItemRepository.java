package sales.savvy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sales.savvy.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // You can add custom queries here if needed
}
