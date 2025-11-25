package sales.savvy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sales.savvy.entity.*;
import sales.savvy.repository.*;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImplementation implements OrderService {

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private CartRepository cartRepo;

    @Autowired
    private CartItemRepository cartItemRepo;

    @Autowired
    private UserRepository userRepo;

    @Transactional
    @Override
    public Order createOrderFromCart(String username, String razorpayOrderId, int amount, String currency) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found for user"));

        List<CartItem> cartItems = cartItemRepo.findByCart(cart);

        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty, cannot create order");
        }

        // 🧾 Create Order
        Order order = new Order();
        order.setId(razorpayOrderId);   // Razorpay Order Id
        order.setAmount(amount);        // Amount in paise
        order.setCurrency(currency);
        order.setStatus("CREATED");
        order.setUser(user);

        // 📦 Convert CartItems → OrderItems
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProd());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProd().getPrice());

            orderItems.add(orderItem);
        }

        order.setItems(orderItems);

        // ✅ Save Order (Cascade saves items)
        Order savedOrder = orderRepo.save(order);

        // 🧹 Clear Cart after Order
        cartItemRepo.deleteAll(cartItems);

        return savedOrder;
    }
}
