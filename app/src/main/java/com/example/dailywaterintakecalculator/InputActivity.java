package com.example.dailywaterintakecalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class InputActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input);

        String name = getIntent().getStringExtra("NAME");
        int age = getIntent().getIntExtra("AGE", 0);

        TextInputEditText etWeight = findViewById(R.id.etWeight);
        RadioGroup rgActivity = findViewById(R.id.rgActivity);
        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        // Back arrow in the toolbar returns to the Personal Information screen
        findViewById(R.id.btnBackArrow).setOnClickListener(v -> finish());

        btnCalculate.setOnClickListener(v -> {
            String weightStr = etWeight.getText().toString().trim();
            if (weightStr.isEmpty()) {
                Toast.makeText(this, "Please enter your weight", Toast.LENGTH_SHORT).show();
                return;
            }
            double weight;
            try {
                weight = Double.parseDouble(weightStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Weight must be a valid number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (weight <= 0) {
                Toast.makeText(this, "Weight must be greater than 0", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(this, "Please select an activity level", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("NAME", name);
            intent.putExtra("AGE", age);
            intent.putExtra("WEIGHT", weight);
            intent.putExtra("ACTIVITY", activity);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
