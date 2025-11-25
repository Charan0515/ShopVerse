package sales.savvy.dto;

import java.util.List;

public class OrderDTO {
    private String id;
    private Integer amount;
    private String currency;
    private String status;
    private String paymentId;
    private List<CartItemDTO> items;

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }
}
