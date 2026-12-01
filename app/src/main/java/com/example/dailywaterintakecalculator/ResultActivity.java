package com.example.dailywaterintakecalculator;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;

/** Screen 4: Result with water intake (ml and litres) and a hydration recommendation. */
public class ResultActivity extends AppCompatActivity {

    private static final int ML_PER_KG = 35;     // formula from the assignment
    private static final int GLASS_ML = 250;     // one glass of water

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Receive data from the Input screen
        Intent data = getIntent();
        String name = data.getStringExtra("NAME");
        int age = data.getIntExtra("AGE", 0);
        double weight = data.getDoubleExtra("WEIGHT", 0);
        String activity = data.getStringExtra("ACTIVITY");

        // Formula: Estimated Daily Water Intake (ml) = Weight (kg) x 35
        double ml = weight * ML_PER_KG;
        double litres = ml / 1000.0;
        int glasses = (int) Math.round(ml / GLASS_ML);

        // Show 68 instead of 68.0 when the weight is a whole number
        String weightText = (weight == Math.floor(weight))
                ? String.valueOf((int) weight) : String.valueOf(weight);

        // Animated water: more water needed = fuller circle (between 45% and 80%)
        WaveView waveView = findViewById(R.id.waveView);
        waveView.setWaterLevel((float) Math.max(0.45, Math.min(0.8, litres / 4.0)));

        // Numbers count up from 0 to the final result
        ValueAnimator counter = ValueAnimator.ofFloat(0f, (float) ml);
        counter.setDuration(1400);
        counter.setInterpolator(new DecelerateInterpolator());
        counter.addUpdateListener(a -> {
            double v = (float) a.getAnimatedValue();
            setText(R.id.tvLitres, String.format(Locale.US, getString(R.string.result_litres), v / 1000.0));
            setText(R.id.tvMl, String.format(Locale.US, getString(R.string.result_ml), v));
        });
        counter.start();
        setText(R.id.tvGlasses, String.format(Locale.US, getString(R.string.result_glasses), glasses));
        setText(R.id.tvName, name);
        setText(R.id.tvAge, String.format(Locale.US, getString(R.string.result_age), age));
        setText(R.id.tvWeight, getString(R.string.result_weight, weightText));
        setText(R.id.tvActivity, activity);
        setText(R.id.tvRec1, String.format(Locale.US, getString(R.string.rec_drink), litres));
        setText(R.id.tvTip, getString(tipFor(activity)));

        MaterialButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        // BACK returns to the Input screen
        btnBack.setOnClickListener(v -> finish());
        findViewById(R.id.btnBackArrow).setOnClickListener(v -> finish());

        // LOGOUT returns to the Splash screen and clears all previous screens
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    /** Hydration tip that changes with the selected activity level. */
    private int tipFor(String activity) {
        if ("High".equals(activity)) return R.string.tip_high;
        if ("Moderate".equals(activity)) return R.string.tip_moderate;
        return R.string.tip_low;
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }
}
