package driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group_9_polar_scoop.R;
import driver.adapters.DeliveryAdapter;
import driver.database.DatabaseHelper;
import driver.models.Delivery;

import java.util.List;

/**
 * Feature 2 — Today's Delivery List (Dashboard)
 *
 * Shows all deliveries assigned to the logged-in driver.
 * Each row displays store name, address, item count, and status.
 *
 * Tapping a row opens OrderDetailActivity (Feature 3 & 4).
 * The list automatically refreshes when returning from OrderDetailActivity.
 */
public class DeliveryListActivity extends AppCompatActivity {

    // Intent key for passing the selected delivery ID to OrderDetailActivity
    public static final String EXTRA_DELIVERY_ID = "DELIVERY_ID";

    // Views
    private ListView  lvDeliveries;
    private TextView  tvDriverName;
    private TextView  tvSummaryPending;
    private TextView  tvSummaryDone;
    private TextView  tvEmpty;
    private Button    btnLogout;

    // Data
    private DatabaseHelper  dbHelper;
    private DeliveryAdapter adapter;
    private List<Delivery>  deliveries;
    private String          driverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_list);

        // Get Driver ID from login screen
        driverId = getIntent().getStringExtra(LoginActivity.EXTRA_DRIVER_ID);
        if (driverId == null) driverId = "DRIVER01";

        // Bind views
        lvDeliveries     = findViewById(R.id.lvDeliveries);
        tvDriverName     = findViewById(R.id.tvDriverName);
        tvSummaryPending = findViewById(R.id.tvSummaryPending);
        tvSummaryDone    = findViewById(R.id.tvSummaryDone);
        tvEmpty          = findViewById(R.id.tvEmpty);
        btnLogout        = findViewById(R.id.btnLogout);

        // Set driver name in header
        tvDriverName.setText("Driver: " + driverId);

        // Init database
        dbHelper = new DatabaseHelper(this);

        // Load data and build adapter
        loadDeliveries();

        // --- List item click: open Order Detail ---
        lvDeliveries.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Delivery selected = deliveries.get(position);
                Intent intent = new Intent(DeliveryListActivity.this, OrderDetailActivity.class);
                intent.putExtra(EXTRA_DELIVERY_ID, selected.getId());
                startActivity(intent);
            }
        });

        // --- Logout: return to login screen ---
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // returns to LoginActivity (which called finish, so this exits the app cleanly)
                Intent intent = new Intent(DeliveryListActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    /**
     * Reload the delivery list from the database and refresh the UI.
     * Called on create and every time we return from OrderDetailActivity.
     */
    private void loadDeliveries() {
        deliveries = dbHelper.getAllDeliveries();

        if (deliveries.isEmpty()) {
            lvDeliveries.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            lvDeliveries.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        // Build or refresh adapter
        if (adapter == null) {
            adapter = new DeliveryAdapter(this, deliveries, dbHelper);
            lvDeliveries.setAdapter(adapter);
        } else {
            deliveries.clear();
            deliveries.addAll(dbHelper.getAllDeliveries());
            adapter.notifyDataSetChanged();
        }

        // Update summary counts in header
        updateSummary();
    }

    /** Counts pending vs completed deliveries and updates the header text. */
    private void updateSummary() {
        int pending   = 0;
        int completed = 0;

        for (Delivery d : deliveries) {
            if (Delivery.STATUS_PENDING.equals(d.getStatus())) {
                pending++;
            } else {
                completed++;
            }
        }

        tvSummaryPending.setText("● " + pending + " Pending");
        tvSummaryDone.setText("● "   + completed + " Done");
    }

    /**
     * Called every time we return to this screen (e.g., after updating a status).
     * Refreshes the list so status changes are immediately visible.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Re-fetch from DB to reflect any status changes made in OrderDetailActivity
        if (adapter != null) {
            List<Delivery> fresh = dbHelper.getAllDeliveries();
            deliveries.clear();
            deliveries.addAll(fresh);
            adapter.notifyDataSetChanged();
            updateSummary();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
