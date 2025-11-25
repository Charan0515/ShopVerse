package sales.savvy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sales.savvy.dto.CartItemDTO;
import sales.savvy.dto.OrderDTO;
import sales.savvy.entity.Order;
import sales.savvy.entity.OrderItem;
import sales.savvy.repository.OrderRepository;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepo;

    @GetMapping("/byUser/{username}")
    public List<OrderDTO> getOrdersByUser(@PathVariable String username) {
        List<Order> orders = orderRepo.findByUserUsername(username);
        return orders.stream().map(order -> {
            OrderDTO dto = new OrderDTO();
            dto.setId(order.getId());
            dto.setAmount(order.getAmount());
            dto.setCurrency(order.getCurrency());
            dto.setStatus(order.getStatus());
            dto.setPaymentId(order.getPaymentId());

            List<CartItemDTO> items = order.getItems().stream().map(oi -> {
                CartItemDTO c = new CartItemDTO();
                c.setProductId(oi.getProduct().getId());
                c.setName(oi.getProduct().getName());
                c.setDescription(oi.getProduct().getDescription());
                c.setPrice(oi.getPrice());
                c.setImage(oi.getProduct().getImage());
                c.setQuantity(oi.getQuantity());
                return c;
            }).collect(Collectors.toList());

            dto.setItems(items);
            return dto;
        }).collect(Collectors.toList());
    }
}
