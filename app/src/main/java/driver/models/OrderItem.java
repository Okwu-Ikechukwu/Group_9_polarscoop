package driver.models;

/**
 * Model class representing a single line item within a delivery order.
 * Maps directly to the 'order_items' table in SQLite.
 */
public class OrderItem {

    private int    id;
    private int    deliveryId;  // foreign key → deliveries.id
    private String itemName;
    private int    quantity;

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    public OrderItem() {}

    public OrderItem(int id, int deliveryId, String itemName, int quantity) {
        this.id         = id;
        this.deliveryId = deliveryId;
        this.itemName   = itemName;
        this.quantity   = quantity;
    }

    // ---------------------------------------------------------------
    // Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public int getDeliveryId()              { return deliveryId; }
    public void setDeliveryId(int deliveryId) { this.deliveryId = deliveryId; }

    public String getItemName()             { return itemName; }
    public void setItemName(String itemName){ this.itemName = itemName; }

    public int getQuantity()                { return quantity; }
    public void setQuantity(int quantity)   { this.quantity = quantity; }
}
