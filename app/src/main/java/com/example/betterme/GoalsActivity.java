
package com.example.betterme;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class GoalsActivity extends AppCompatActivity {

    private Spinner spinnerGoalsHabit, spinnerTargetUnit;
    private EditText etTargetValue;
    private TextView tvCurrentGoal;
    private Button btnSaveGoal;

    private DatabaseHelper db;
    private String userEmail;
    private boolean isDarkMode;

    private ArrayList<Integer> habitIds = new ArrayList<>();
    private ArrayList<String> habitNames = new ArrayList<>();
    private boolean loadingHabit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);

        db = new DatabaseHelper(this);

        spinnerGoalsHabit = findViewById(R.id.spinnerGoalsHabit);
        spinnerTargetUnit = findViewById(R.id.spinnerTargetUnit);
        etTargetValue = findViewById(R.id.etTargetValue);
        tvCurrentGoal = findViewById(R.id.tvCurrentGoal);
        btnSaveGoal = findViewById(R.id.btnSaveGoal);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyGoalsTheme(findViewById(android.R.id.content));

        userEmail = getIntent().getStringExtra("user_email");

        if (userEmail == null || userEmail.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Please login again.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        loadHabits();

        spinnerGoalsHabit.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (!loadingHabit) {
                            showSavedGoal();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                });

        btnSaveGoal.setOnClickListener(v -> saveGoal());
    }

    private void applyGoalsTheme(View view) {

        int background = isDarkMode
                ? Color.rgb(25, 32, 29)
                : Color.rgb(244, 247, 245);

        int text = isDarkMode
                ? Color.rgb(240, 245, 241)
                : Color.rgb(24, 60, 45);

        int green = isDarkMode
                ? Color.rgb(103, 196, 145)
                : Color.rgb(36, 122, 84);

        if (view instanceof ViewGroup) {
            view.setBackgroundColor(background);

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyGoalsTheme(group.getChildAt(i));
            }
        }

        if (view instanceof EditText) {
            EditText editText = (EditText) view;
            editText.setTextColor(text);
            editText.setHintTextColor(
                    isDarkMode ? Color.LTGRAY : Color.GRAY
            );
            editText.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );
        } else if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextColor(text);
        }

        if (view instanceof Button) {
            Button button = (Button) view;
            button.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );
            button.setTextColor(Color.WHITE);
        }

        if (view instanceof Spinner) {
            view.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );
        }
    }

    private void loadHabits() {

        loadingHabit = true;
        habitIds.clear();
        habitNames.clear();

        Cursor cursor = db.getHabitsWithTargets(userEmail);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                habitIds.add(cursor.getInt(0));
                habitNames.add(cursor.getString(1));
            }
            cursor.close();
        }

        if (habitNames.isEmpty()) {
            habitNames.add("No habits available");
            spinnerGoalsHabit.setEnabled(false);
            btnSaveGoal.setEnabled(false);

            tvCurrentGoal.setText(
                    "Please add a habit from your Dashboard first."
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                habitNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerGoalsHabit.setAdapter(adapter);
        loadingHabit = false;

        if (!habitIds.isEmpty()) {
            showSavedGoal();
        }
    }

    private void showSavedGoal() {

        int position = spinnerGoalsHabit.getSelectedItemPosition();

        if (position < 0 || position >= habitIds.size()) {
            return;
        }

        Cursor cursor = db.getHabitTarget(habitIds.get(position));

        if (cursor == null) {
            return;
        }

        if (cursor.moveToFirst()) {
            double target = cursor.getDouble(0);
            String unit = cursor.getString(1);

            if (target > 0) {
                etTargetValue.setText(
                        target == (long) target
                                ? String.valueOf((long) target)
                                : String.format(
                                Locale.getDefault(),
                                "%s",
                                target
                        )
                );

                if (unit != null) {
                    for (int i = 0;
                         i < spinnerTargetUnit.getCount(); i++) {

                        if (spinnerTargetUnit.getItemAtPosition(i)
                                .toString().equalsIgnoreCase(unit)) {
                            spinnerTargetUnit.setSelection(i);
                            break;
                        }
                    }
                }

                tvCurrentGoal.setText(
                        "Your target: " + target + " " +
                                (unit == null ? "" : unit) +
                                " per day"
                );
            } else {
                etTargetValue.setText("");
                tvCurrentGoal.setText(
                        "No target set for this habit yet."
                );
            }
        }

        cursor.close();
    }

    private void saveGoal() {

        int position = spinnerGoalsHabit.getSelectedItemPosition();

        if (position < 0 || position >= habitIds.size()) {
            Toast.makeText(
                    this,
                    "Please add a habit first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String valueText = etTargetValue.getText().toString().trim();

        if (valueText.isEmpty()) {
            etTargetValue.setError("Enter your daily target");
            return;
        }

        double target;

        try {
            target = Double.parseDouble(valueText);
        } catch (NumberFormatException e) {
            etTargetValue.setError("Enter a valid number");
            return;
        }

        if (target <= 0) {
            etTargetValue.setError(
                    "Target must be greater than zero"
            );
            return;
        }

        String unit = spinnerTargetUnit.getSelectedItem().toString();

        boolean saved = db.updateHabitTarget(
                habitIds.get(position),
                target,
                unit
        );

        if (saved) {
            tvCurrentGoal.setText(
                    "Your target: " + target + " " +
                            unit + " per day"
            );

            Toast.makeText(
                    this,
                    "Goal saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "Unable to save goal.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }
        super.onDestroy();
    }
}
