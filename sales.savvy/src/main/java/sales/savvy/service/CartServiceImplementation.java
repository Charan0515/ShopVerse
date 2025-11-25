package sales.savvy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sales.savvy.dto.CartData;
import sales.savvy.dto.CartItemDTO;
import sales.savvy.entity.Cart;
import sales.savvy.entity.CartItem;
import sales.savvy.entity.Product;
import sales.savvy.entity.User;
import sales.savvy.repository.CartItemRepository;
import sales.savvy.repository.CartRepository;
import sales.savvy.repository.ProductRepository;
import sales.savvy.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartServiceImplementation implements CartService {

    @Autowired
    private CartRepository cartRepo;

    @Autowired
    private CartItemRepository itemRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ProductRepository prodRepo;

    @Transactional
    @Override
    public void addToCart(CartData data) {
        // Find user
        User user = userRepo.findByUsername(data.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get or create cart
        Cart cart = cartRepo.findByUser(user)
                .orElseGet(() -> cartRepo.save(new Cart(user)));

        // Find product
        Product prod = prodRepo.findById(data.getProd().getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int qty = data.getQuantity() != null ? data.getQuantity() : 1;

        // Check if item already exists in cart
        Optional<CartItem> existing = itemRepo.findByCartAndProd(cart, prod);

        CartItem item = existing
                .map(ci -> { ci.setQuantity(ci.getQuantity() + qty); return ci; })
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setCart(cart);
                    ci.setProd(prod);
                    ci.setQuantity(qty);
                    return ci;
                });

        itemRepo.save(item);
    }

    @Transactional
    @Override
    public void updateCartItem(CartData data) {
        User user = userRepo.findByUsername(data.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product prod = prodRepo.findById(data.getProd().getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem item = itemRepo.findByCartAndProd(cart, prod)
                .orElseThrow(() -> new RuntimeException("CartItem not found"));

        int newQty = data.getQuantity();
        if (newQty > 0) {
            item.setQuantity(newQty);
            itemRepo.save(item);
        } else {
            itemRepo.delete(item);
        }
    }

    @Transactional
    @Override
    public void deleteCartItem(String username, Long productId) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product prod = prodRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        itemRepo.findByCartAndProd(cart, prod)
                .ifPresent(itemRepo::delete);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CartItemDTO> getCartItems(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepo.findByUser(user)
                .orElse(null);

        if (cart == null) return new ArrayList<>();

        List<CartItem> cartItems = itemRepo.findByCart(cart);

        List<CartItemDTO> dtoList = new ArrayList<>();
        for (CartItem ci : cartItems) {
            Product p = ci.getProd();
            dtoList.add(new CartItemDTO(
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    p.getPrice(),
                    p.getImage(),
                    ci.getQuantity()
            ));
        }
        return dtoList;
    }
}
