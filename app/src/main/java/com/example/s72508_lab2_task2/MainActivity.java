package com.example.s72508_lab2_task2;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    // Declare view references
    private ImageView imgLogo;
    private EditText edtName;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private CheckBox cbNewsletter;
    private Switch switchNotify;
    private Spinner spnCountry;
    private Button btnSubmit;
    private TextView txtResult;
    private TextView labelCountry; // Added reference for the country label

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 2) Initialize references using findViewById
        imgLogo = findViewById(R.id.imgLogo);
        edtName = findViewById(R.id.edtName);
        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        cbNewsletter = findViewById(R.id.cbNewsletter);
        switchNotify = findViewById(R.id.switchNotify);
        spnCountry = findViewById(R.id.spnCountry);
        btnSubmit = findViewById(R.id.btnSubmit);
        txtResult = findViewById(R.id.txtResult);
        // Assuming the TextView for the country label has an ID,
        // but since the XML didn't provide one, we will find it by its parent/surrounding structure.
        // For simplicity and adherence to the layout structure, we'll assume the surrounding
        // TextView/Container is found or we'll modify the Spinner visibility only.
        // A better practice would be to wrap the TextView and Spinner in a LinearLayout and hide that.

        // --- Task 2 Modifications Start ---

        // 1. Disable button initially
        btnSubmit.setEnabled(false);

        // 2. Preset Male radio button
        rbMale.setChecked(true);
        imgLogo.setImageResource(R.drawable.ic_male); // Set initial image

        // 3. Conditional Visibility: Hide Spinner (assuming we only hide the Spinner itself)
        // Note: You must ensure spnCountry is hidden initially in the XML or here.
        spnCountry.setVisibility(View.GONE);

        // 4. Implement TextWatcher for edtName validation and button enabling
        edtName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Enable button only when name length is >= 3
                btnSubmit.setEnabled(s.length() >= 3);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 5. RadioGroup listener for image change
        rgGender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged (RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbMale) {
                    imgLogo.setImageResource(R.drawable.ic_male);
                } else if (checkedId == R.id.rbFemale) {
                    imgLogo.setImageResource(R.drawable.ic_female);
                }
            }
        });

        // 6. CheckBox listener for Conditional Visibility
        cbNewsletter.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Toggle visibility of the spinner
            if (isChecked) {
                spnCountry.setVisibility(View.VISIBLE);
            } else {
                spnCountry.setVisibility(View.GONE);
            }
        });

        // 7. Spinner adapter (from strings.xml)
        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this, R.array.countries,
                        android.R.layout.simple_spinner_item
                );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCountry.setAdapter(adapter);

        // 8. Spinner-based Image Change
        spnCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCountry = parent.getItemAtPosition(position).toString();
                int drawableId = R.drawable.ic_logo; // Default

                if (selectedCountry.equals("Malaysia")) {
                    drawableId = R.drawable.ic_malaysia;
                } else if (selectedCountry.equals("Indonesia")) {
                    drawableId = R.drawable.ic_indonesia;
                } else if (selectedCountry.equals("Singapore")) {
                    drawableId = R.drawable.ic_singapore;
                } else if (selectedCountry.equals("Thailand")) {
                    drawableId = R.drawable.ic_thailand;
                } else if (selectedCountry.equals("Brunei")) {
                    drawableId = R.drawable.ic_brunei;
                }

                imgLogo.setImageResource(drawableId);
                // Note: The gender listener will override this if gender is changed after country selection.
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optionally revert to default logo
            }
        });

        // 9. Button click listener
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleSubmit();
            }
        });
    }

    private void handleSubmit() {
        // Read EditText
        String name = edtName.getText().toString().trim();

        // Validate Name (length check handled by TextWatcher, but keep empty check for robustness)
        if (name.isEmpty() || name.length() < 3) {
            edtName.setError("Name must be at least 3 characters");
            edtName.requestFocus();
            return;
        }

        // Read RadioGroup
        String gender = "";
        int selectedId = rgGender.getCheckedRadioButtonId();

        // Validation Check: Show Toast if no gender selected
        if (selectedId == R.id.rbMale) {
            gender = "Male";
        } else if (selectedId == R.id.rbFemale) {
            gender = "Female";
        } else {
            Toast.makeText(this, "Please select a gender.", Toast.LENGTH_SHORT).show();
            return; // Stop submission if no gender selected
        }

        // Read CheckBox / Switch / Spinner
        boolean wantsNewsletter = cbNewsletter.isChecked();
        boolean notifyEnabled = switchNotify.isChecked();

        // Only read country if spinner is visible (optional check, but safer)
        String country = "N/A (Hidden)";
        if (spnCountry.getVisibility() == View.VISIBLE) {
            country = spnCountry.getSelectedItem().toString();
        }

        // Compose summary
        String summary = "Name: " + name +
                "\nGender: " + gender +
                "\nCountry: " + country +
                "\nNewsletter: " + (wantsNewsletter ? "Yes" : "No") +
                "\nNotifications: " + (notifyEnabled ? "On" : "Off");

        // Update UI & show toast
        txtResult.setText(summary);
        Toast.makeText(this, "Submitted!", Toast.LENGTH_SHORT).show();
    }
}