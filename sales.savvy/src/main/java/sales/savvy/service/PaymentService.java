package sales.savvy.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // Create Razorpay Order
    public Order createRzpOrder(int amountPaise) throws RazorpayException {

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject obj = new JSONObject();
        obj.put("amount", amountPaise);
        obj.put("currency", "INR");
        obj.put("receipt", "rcpt_" + System.currentTimeMillis());
        obj.put("payment_capture", 1);

        return client.orders.create(obj);
    }

    // Verify Razorpay Signature
    public boolean verifySignature(String orderId, String paymentId, String signature) {

        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        try {
            Utils.verifyPaymentSignature(options, keySecret);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getKeyId() {
        return keyId;
    }
}
