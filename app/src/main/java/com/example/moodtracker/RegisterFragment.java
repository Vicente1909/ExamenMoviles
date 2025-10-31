package com.example.moodtracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegisterFragment extends Fragment {
    private RadioGroup moodRadioGroup;
    private EditText activitiesEditText;
    private EditText placesEditText;
    private EditText eventsEditText;
    private Button saveButton;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);

        dbHelper = new DatabaseHelper(getContext());

        moodRadioGroup = view.findViewById(R.id.moodRadioGroup);
        activitiesEditText = view.findViewById(R.id.activitiesEditText);
        placesEditText = view.findViewById(R.id.placesEditText);
        eventsEditText = view.findViewById(R.id.eventsEditText);
        saveButton = view.findViewById(R.id.saveButton);

        saveButton.setOnClickListener(v -> saveMoodEntry());

        return view;
    }

    private void saveMoodEntry() {
        int selectedMoodId = moodRadioGroup.getCheckedRadioButtonId();

        if (selectedMoodId == -1) {
            Toast.makeText(getContext(), "Por favor selecciona un estado de ánimo",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int moodLevel = 0;
        if (selectedMoodId == R.id.radioHigh) {
            moodLevel = 3;
        } else if (selectedMoodId == R.id.radioNeutral) {
            moodLevel = 2;
        } else if (selectedMoodId == R.id.radioLow) {
            moodLevel = 1;
        }

        String activities = activitiesEditText.getText().toString();
        String places = placesEditText.getText().toString();
        String events = eventsEditText.getText().toString();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String date = sdf.format(new Date());

        MoodEntry entry = new MoodEntry(date, moodLevel, activities, places, events);
        long result = dbHelper.insertMoodEntry(entry);

        if (result != -1) {
            Toast.makeText(getContext(), "Registro guardado exitosamente",
                    Toast.LENGTH_SHORT).show();
            clearFields();

            // Actualizar la última vez que se registró
            getContext().getSharedPreferences("MoodTracker", getContext().MODE_PRIVATE)
                    .edit()
                    .putLong("lastEntry", System.currentTimeMillis())
                    .apply();
        } else {
            Toast.makeText(getContext(), "Error al guardar el registro",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        moodRadioGroup.clearCheck();
        activitiesEditText.setText("");
        placesEditText.setText("");
        eventsEditText.setText("");
    }
}