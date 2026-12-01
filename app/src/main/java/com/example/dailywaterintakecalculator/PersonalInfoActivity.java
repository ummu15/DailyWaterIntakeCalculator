package com.example.dailywaterintakecalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Screen 2: Personal information (Name and Age) with Toast validation. */
public class PersonalInfoActivity extends AppCompatActivity {

    private TextInputEditText etName;
    private TextInputEditText etAge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        MaterialButton btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> goNext());

        // Pressing "Done" on the keyboard works the same as tapping START
        etAge.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                goNext();
                return true;
            }
            return false;
        });
    }

    private void goNext() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        String ageStr = etAge.getText() == null ? "" : etAge.getText().toString().trim();

        if (name.isEmpty()) {
            showToast(R.string.err_name);
            etName.requestFocus();
            return;
        }
        if (ageStr.isEmpty()) {
            showToast(R.string.err_age_empty);
            etAge.requestFocus();
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            showToast(R.string.err_age_invalid);
            return;
        }
        if (age <= 0) {
            showToast(R.string.err_age_invalid);
            etAge.requestFocus();
            return;
        }

        // Pass Name and Age to the next screen using Intent
        Intent intent = new Intent(this, InputActivity.class);
        intent.putExtra("NAME", name);
        intent.putExtra("AGE", age);
        startActivity(intent);
    }

    private void showToast(int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }
}
