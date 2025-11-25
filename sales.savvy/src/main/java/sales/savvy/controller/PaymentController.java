package sales.savvy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.razorpay.*;
import org.json.JSONObject;

import sales.savvy.dto.CartItemDTO;
import sales.savvy.dto.OrderDTO;
import sales.savvy.entity.Order;
import sales.savvy.entity.OrderItem;
import sales.savvy.repository.UserRepository;
import sales.savvy.service.OrderService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/razorpay")
public class PaymentController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private OrderService orderService;

    private final String KEY_ID = "rzp_test_Rhh7klBhZ38hV4";
    private final String KEY_SECRET = "OEvipvpIKHpfOrRIqHM933X1";

    // ✅ CREATE ORDER
    @PostMapping("/createOrder")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> data) {

        System.out.println("========= CREATE ORDER PAYLOAD =========");
        System.out.println(data);
        System.out.println("=======================================");

        try {
            String username = data.get("username").toString();

            // ✅ Amount coming from frontend is already in PAISE
            int amountInPaise = Integer.parseInt(data.get("amount").toString());

            System.out.println("✅ Received amount (paise): " + amountInPaise);

            // ✅ Optional safety check
            if (amountInPaise > 60000000) {  // 1,00,000 INR max (in paise)
                throw new RuntimeException("Amount too large! Max allowed is ₹1,00,000");
            }

            RazorpayClient client = new RazorpayClient(KEY_ID, KEY_SECRET);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);  // ✅ No multiplication
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_rcpt_" + System.currentTimeMillis());

            com.razorpay.Order razorOrder = client.orders.create(orderRequest);

            System.out.println("✅ Razorpay Order Created: " + razorOrder);

            return Map.of(
                    "orderId", razorOrder.get("id"),
                    "amount", amountInPaise,
                    "currency", "INR",
                    "key", KEY_ID
            );

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Razorpay Order error: " + e.getMessage());
        }
    }

    // ✅ PAYMENT SUCCESS CALLBACK
    @PostMapping("/paymentSuccess")
    public OrderDTO paymentSuccess(@RequestBody Map<String, Object> data) {

        System.out.println("\n=========== PAYMENT SUCCESS PAYLOAD ==========");
        System.out.println(data);
        System.out.println("==============================================\n");

        try {
            String razorpayPaymentId = data.get("razorpay_payment_id").toString();
            String razorpayOrderId = data.get("razorpay_order_id").toString();
            String razorpaySignature = data.get("razorpay_signature").toString();
            String username = data.get("username").toString();

            // ✅ Amount coming from frontend is already in PAISE
            int amountInPaise = Integer.parseInt(data.get("amount").toString());

            System.out.println("✅ Amount received in paise: " + amountInPaise);

            // ✅ Verify Razorpay signature
            JSONObject params = new JSONObject();
            params.put("razorpay_order_id", razorpayOrderId);
            params.put("razorpay_payment_id", razorpayPaymentId);
            params.put("razorpay_signature", razorpaySignature);

            Utils.verifyPaymentSignature(params, KEY_SECRET);

            System.out.println("✅ Razorpay Signature verified");

            // ✅ Save order in DB
            Order order = orderService.createOrderFromCart(
                    username,
                    razorpayOrderId,
                    amountInPaise,  // Store paise or convert here based on your DB design
                    "INR"
            );

            order.setPaymentId(razorpayPaymentId);
            order.setStatus("PAID");

            OrderDTO dto = new OrderDTO();
            dto.setId(order.getId());
            dto.setAmount(order.getAmount());
            dto.setCurrency(order.getCurrency());
            dto.setStatus(order.getStatus());
            dto.setPaymentId(order.getPaymentId());

            List<CartItemDTO> items = new ArrayList<>();

            for (OrderItem oi : order.getItems()) {
                CartItemDTO cartItem = new CartItemDTO();
                cartItem.setProductId(oi.getProduct().getId());
                cartItem.setName(oi.getProduct().getName());
                cartItem.setDescription(oi.getProduct().getDescription());
                cartItem.setPrice(oi.getPrice());
                cartItem.setImage(oi.getProduct().getImage());
                cartItem.setQuantity(oi.getQuantity());
                items.add(cartItem);
            }

            dto.setItems(items);

            System.out.println("✅ Order saved successfully: " + order.getId());

            return dto;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Payment verification failed: " + e.getMessage());
        }
    }
}

