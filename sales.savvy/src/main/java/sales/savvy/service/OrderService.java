package sales.savvy.service;

import sales.savvy.entity.Order;

public interface OrderService {

    Order createOrderFromCart(String username, String razorpayOrderId, int amount, String currency);

}
