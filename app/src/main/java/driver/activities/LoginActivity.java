package driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group_9_polar_scoop.R;

/**
 * Feature 1 — Driver Login (Authentication)
 *
 * A simple login screen that checks a hardcoded Driver ID and password.
 * No real backend is required for this PoC.
 *
 * Valid credentials:
 *   Driver ID : driver
 *   Password  : password
 *
 * On success, the driver's ID is passed to DeliveryListActivity via Intent extras.
 */
public class LoginActivity extends AppCompatActivity {

    // Hardcoded credentials (PoC only — replace with real auth in production)
    private static final String VALID_DRIVER_ID = "driver";
    private static final String VALID_PASSWORD   = "password";

    // Intent key used to pass the driver ID to the next screen
    public static final String EXTRA_DRIVER_ID  = "DRIVER_ID";

    // Views
    private EditText etDriverId;
    private EditText etPassword;
    private TextView tvError;
    private Button   btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Bind views
        etDriverId = findViewById(R.id.etDriverId);
        etPassword = findViewById(R.id.etPassword);
        tvError    = findViewById(R.id.tvError);
        btnLogin   = findViewById(R.id.btnLogin);

        // Login button click handler
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    /**
     * Validates the entered credentials.
     * Shows an error message if invalid, or navigates to the dashboard if valid.
     */
    private void attemptLogin() {
        String driverId = etDriverId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Validation: empty fields ---
        if (driverId.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.error_fill_fields));
            return;
        }

        // --- Validation: credential check (case-insensitive for Driver ID) ---
        if (driverId.equalsIgnoreCase(VALID_DRIVER_ID) && password.equals(VALID_PASSWORD)) {
            // SUCCESS — navigate to delivery list
            Intent intent = new Intent(LoginActivity.this, DeliveryListActivity.class);
            intent.putExtra(EXTRA_DRIVER_ID, driverId.toUpperCase());
            startActivity(intent);
            finish(); // prevent going back to login with the back button
        } else {
            showError(getString(R.string.error_invalid_credentials));
        }
    }

    /** Shows the error TextView with the given message. */
    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}
