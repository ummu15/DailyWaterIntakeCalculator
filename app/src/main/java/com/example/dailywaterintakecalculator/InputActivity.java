package com.example.dailywaterintakecalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Screen 3: Weight and Activity Level, with CALCULATE and LOGOUT buttons. */
public class InputActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input);

        // Receive data from Personal Information screen
        String name = getIntent().getStringExtra("NAME");
        int age = getIntent().getIntExtra("AGE", 0);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        TextInputEditText etWeight = findViewById(R.id.etWeight);
        RadioGroup rgActivity = findViewById(R.id.rgActivity);
        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        // Personal greeting, e.g. "Nice, Aisyah."
        tvGreeting.setText(getString(R.string.input_title, name));

        // Back arrow returns to the Personal Information screen
        findViewById(R.id.btnBackArrow).setOnClickListener(v -> finish());

        btnCalculate.setOnClickListener(v -> {
            String weightStr = etWeight.getText() == null ? "" : etWeight.getText().toString().trim();
            if (weightStr.isEmpty()) {
                Toast.makeText(this, R.string.err_weight_empty, Toast.LENGTH_SHORT).show();
                etWeight.requestFocus();
                return;
            }
            double weight;
            try {
                weight = Double.parseDouble(weightStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.err_weight_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            if (weight <= 0) {
                Toast.makeText(this, R.string.err_weight_invalid, Toast.LENGTH_SHORT).show();
                etWeight.requestFocus();
                return;
            }

            String activity;
            int checked = rgActivity.getCheckedRadioButtonId();
            if (checked == R.id.rbLow) {
                activity = "Low";
            } else if (checked == R.id.rbModerate) {
                activity = "Moderate";
            } else if (checked == R.id.rbHigh) {
                activity = "High";
            } else {
                Toast.makeText(this, R.string.err_activity, Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass all data to the Result screen using Intent
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("NAME", name);
            intent.putExtra("AGE", age);
            intent.putExtra("WEIGHT", weight);
            intent.putExtra("ACTIVITY", activity);
            startActivity(intent);
        });

        // LOGOUT returns to the Splash screen and clears all previous screens
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
