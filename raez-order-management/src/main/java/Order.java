import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Order {
    private final SimpleStringProperty orderId;
    private final SimpleStringProperty customer;
    private final SimpleStringProperty product;
    private final SimpleIntegerProperty quantity;
    private final SimpleStringProperty date;
    private final SimpleStringProperty amount;
    private final SimpleStringProperty status;

    public Order(String orderId, String customer, String product, int quantity, String date, String amount, String status) {
        this.orderId = new SimpleStringProperty(orderId);
        this.customer = new SimpleStringProperty(customer);
        this.product = new SimpleStringProperty(product);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.date = new SimpleStringProperty(date);
        this.amount = new SimpleStringProperty(amount);
        this.status = new SimpleStringProperty(status);
    }

    public String getOrderId() {
        return orderId.get();
    }

    public String getCustomer() {
        return customer.get();
    }

    public String getProduct() {
        return product.get();
    }

    public int getQuantity() {
        return quantity.get();
    }

    public String getDate() {
        return date.get();
    }

    public String getAmount() {
        return amount.get();
    }

    public String getStatus() {
        return status.get();
    }
}
