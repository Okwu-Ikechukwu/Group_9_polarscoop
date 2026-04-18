package driver.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group_9_polar_scoop.R;
import driver.database.DatabaseHelper;
import driver.models.Delivery;
import driver.models.OrderItem;

import java.util.List;

/**
 * Feature 3 — Order Details View
 * Feature 4 — Update Delivery Status
 *
 * Displays the full details of a selected delivery:
 *   - Store name & address (prominently in header)
 *   - Current status badge
 *   - A list of all order items with quantities
 *   - (If failed) the reason for failure
 *
 * Two large buttons allow the driver to:
 *   - Mark as Delivered  → sets status to DELIVERED immediately
 *   - Mark as Failed     → prompts for a short reason, then sets FAILED
 *
 * After updating, the activity finishes so DeliveryListActivity.onResume()
 * refreshes the list automatically.
 */
public class OrderDetailActivity extends AppCompatActivity {

    // Views — Header
    private TextView tvDetailStoreName;
    private TextView tvDetailAddress;
    private TextView tvDetailStatus;

    // Views — Body
    private LinearLayout llOrderItems;
    private LinearLayout llFailedReason;
    private TextView     tvFailedReason;

    // Views — Action Buttons
    private Button btnMarkDelivered;
    private Button btnMarkFailed;
    private Button btnBack;

    // Data
    private DatabaseHelper dbHelper;
    private Delivery       delivery;
    private int            deliveryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        // Get the delivery ID passed from DeliveryListActivity
        deliveryId = getIntent().getIntExtra(DeliveryListActivity.EXTRA_DELIVERY_ID, -1);
        if (deliveryId == -1) {
            Toast.makeText(this, "Error: delivery not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bind views
        tvDetailStoreName = findViewById(R.id.tvDetailStoreName);
        tvDetailAddress   = findViewById(R.id.tvDetailAddress);
        tvDetailStatus    = findViewById(R.id.tvDetailStatus);
        llOrderItems      = findViewById(R.id.llOrderItems);
        llFailedReason    = findViewById(R.id.llFailedReason);
        tvFailedReason    = findViewById(R.id.tvFailedReason);
        btnMarkDelivered  = findViewById(R.id.btnMarkDelivered);
        btnMarkFailed     = findViewById(R.id.btnMarkFailed);
        btnBack           = findViewById(R.id.btnBack);

        // Init database and load delivery
        dbHelper = new DatabaseHelper(this);
        delivery = dbHelper.getDeliveryById(deliveryId);

        if (delivery == null) {
            Toast.makeText(this, "Delivery record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Populate UI with delivery data
        populateUI();

        // --- Back button ---
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // --- Mark as Delivered ---
        btnMarkDelivered.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmMarkDelivered();
            }
        });

        // --- Mark as Failed ---
        btnMarkFailed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFailedReasonDialog();
            }
        });
    }

    // ---------------------------------------------------------------
    // UI Population
    // ---------------------------------------------------------------

    /**
     * Fills all views with data from the current Delivery object.
     * Also dynamically inflates order item rows.
     */
    private void populateUI() {
        // Header
        tvDetailStoreName.setText(delivery.getStoreName());
        tvDetailAddress.setText(delivery.getAddress());

        // Status badge
        String status = delivery.getStatus();
        tvDetailStatus.setText(status);

        switch (status) {
            case Delivery.STATUS_DELIVERED:
                tvDetailStatus.getBackground().setTint(
                        getResources().getColor(R.color.statusDelivered));
                // Hide action buttons — already actioned
                disableActionButtons("Already marked as DELIVERED");
                break;

            case Delivery.STATUS_FAILED:
                tvDetailStatus.getBackground().setTint(
                        getResources().getColor(R.color.statusFailed));
                // Show failure reason card
                if (delivery.getFailedReason() != null && !delivery.getFailedReason().isEmpty()) {
                    tvFailedReason.setText(delivery.getFailedReason());
                    llFailedReason.setVisibility(View.VISIBLE);
                }
                disableActionButtons("Already marked as FAILED");
                break;

            default: // PENDING — buttons remain active
                tvDetailStatus.getBackground().setTint(
                        getResources().getColor(R.color.statusPending));
                break;
        }

        // Dynamically add order item rows
        List<OrderItem> items = dbHelper.getItemsForDelivery(deliveryId);
        llOrderItems.removeAllViews(); // clear in case of re-use

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);

            // Inflate item_order_item.xml and bind data
            View row = inflater.inflate(R.layout.item_order_item, llOrderItems, false);
            TextView tvName = row.findViewById(R.id.tvItemName);
            TextView tvQty  = row.findViewById(R.id.tvItemQty);

            tvName.setText(item.getItemName());
            tvQty.setText("x" + item.getQuantity());

            // Fix the quantity badge colour — reuse colorPrimary instead of orange
            tvQty.getBackground().setTint(getResources().getColor(R.color.colorPrimary));

            llOrderItems.addView(row);

            // Add a thin divider between items (except after the last one)
            if (i < items.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(0, 0, 0, 0);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(getResources().getColor(R.color.divider));
                llOrderItems.addView(divider);
            }
        }
    }

    /**
     * Greys out and disables both action buttons with a message.
     * Called when the delivery has already been actioned.
     */
    private void disableActionButtons(String message) {
        btnMarkDelivered.setEnabled(false);
        btnMarkFailed.setEnabled(false);
        btnMarkDelivered.setAlpha(0.4f);
        btnMarkFailed.setAlpha(0.4f);
        btnMarkDelivered.setText(message);
        btnMarkFailed.setText("Status already updated");
    }

    // ---------------------------------------------------------------
    // Feature 4 — Status Update Handlers
    // ---------------------------------------------------------------

    /**
     * Shows a simple confirmation dialog before marking as delivered.
     */
    private void confirmMarkDelivered() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Delivery")
                .setMessage("Mark delivery to " + delivery.getStoreName() + " as DELIVERED?")
                .setPositiveButton(getString(R.string.dialog_confirm),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                updateStatus(Delivery.STATUS_DELIVERED, null);
                            }
                        })
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .show();
    }

    /**
     * Shows a dialog asking for the reason the delivery failed.
     * The reason is optional — driver can leave it blank.
     */
    private void showFailedReasonDialog() {
        // Inflate a simple EditText dialog
        final EditText etReason = new EditText(this);
        etReason.setHint(getString(R.string.dialog_hint));
        etReason.setPadding(40, 20, 40, 20);
        etReason.setSingleLine(false);
        etReason.setMinLines(2);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_failed_title))
                .setMessage("Delivery to: " + delivery.getStoreName())
                .setView(etReason)
                .setPositiveButton(getString(R.string.dialog_confirm),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String reason = etReason.getText().toString().trim();
                                updateStatus(Delivery.STATUS_FAILED,
                                        reason.isEmpty() ? "No reason given" : reason);
                            }
                        })
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .show();
    }

    /**
     * Writes the new status to the database and navigates back to the delivery list.
     *
     * @param newStatus     One of Delivery.STATUS_* constants
     * @param failedReason  Reason string if failed, null otherwise
     */
    private void updateStatus(String newStatus, String failedReason) {
        int rowsAffected = dbHelper.updateDeliveryStatus(deliveryId, newStatus, failedReason);

        if (rowsAffected > 0) {
            Toast.makeText(this,
                    "✔ Status updated to " + newStatus,
                    Toast.LENGTH_SHORT).show();
            // Go back — DeliveryListActivity.onResume() will refresh the list
            finish();
        } else {
            Toast.makeText(this,
                    "Error updating status. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
