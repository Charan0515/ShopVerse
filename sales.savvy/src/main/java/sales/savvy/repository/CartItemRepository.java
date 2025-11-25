package sales.savvy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sales.savvy.entity.CartItem;
import sales.savvy.entity.Cart;
import sales.savvy.entity.Product;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    Optional<CartItem> findByCartAndProd(Cart cart, Product prod);
    
    List<CartItem> findByCart(Cart cart);
}
