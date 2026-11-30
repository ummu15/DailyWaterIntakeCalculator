package com.example.dailywaterintakecalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        Intent data = getIntent();
        String name = data.getStringExtra("NAME");
        int age = data.getIntExtra("AGE", 0);
        double weight = data.getDoubleExtra("WEIGHT", 0);
        String activity = data.getStringExtra("ACTIVITY");

        // Formula: Estimated Daily Water Intake (ml) = Weight (kg) x 35
        double ml = weight * 35;
        double litres = ml / 1000.0;

        // Show 68 instead of 68.0 when the weight is a whole number
        String weightText = (weight == Math.floor(weight))
                ? String.valueOf((int) weight) : String.valueOf(weight);

        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvAge)).setText(
                String.format(Locale.US, getString(R.string.result_age), age));
        ((TextView) findViewById(R.id.tvWeight)).setText(
                getString(R.string.result_weight, weightText));
        ((TextView) findViewById(R.id.tvActivity)).setText(activity);
        ((TextView) findViewById(R.id.tvMl)).setText(
                String.format(Locale.US, getString(R.string.result_ml), ml));
        ((TextView) findViewById(R.id.tvLitres)).setText(
                String.format(Locale.US, getString(R.string.result_litres), litres));
        ((TextView) findViewById(R.id.tvRec1)).setText(
                String.format(Locale.US, getString(R.string.rec_drink), litres));

        MaterialButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> finish()); // returns to Input screen

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
