package driver.models;

/**
 * Model class representing a single delivery assignment.
 * Maps directly to the 'deliveries' table in SQLite.
 */
public class Delivery {

    // Status constants — used throughout the app
    public static final String STATUS_PENDING   = "PENDING";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_FAILED    = "FAILED";

    private int    id;
    private String storeName;
    private String address;
    private String status;
    private String failedReason; // optional, only set when status = FAILED

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    public Delivery() {}

    public Delivery(int id, String storeName, String address, String status, String failedReason) {
        this.id           = id;
        this.storeName    = storeName;
        this.address      = address;
        this.status       = status;
        this.failedReason = failedReason;
    }

    // ---------------------------------------------------------------
    // Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getStoreName()                       { return storeName; }
    public void setStoreName(String storeName)         { this.storeName = storeName; }

    public String getAddress()                         { return address; }
    public void setAddress(String address)             { this.address = address; }

    public String getStatus()                          { return status; }
    public void setStatus(String status)               { this.status = status; }

    public String getFailedReason()                    { return failedReason; }
    public void setFailedReason(String failedReason)   { this.failedReason = failedReason; }
}
