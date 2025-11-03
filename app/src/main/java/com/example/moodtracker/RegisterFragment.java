package com.example.moodtracker;

import android.app.AlertDialog;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RegisterFragment extends Fragment {
    private RadioGroup moodRadioGroup;
    private ChipGroup activitiesChipGroup, placesChipGroup, eventsChipGroup;
    private Button saveButton;
    private Button addActivityButton, addPlaceButton, addEventButton;
    private DatabaseHelper dbHelper;
    private PreferencesHelper prefsHelper;

    // Conjuntos para rastrear elementos seleccionados
    private Set<String> selectedActivities = new HashSet<>();
    private Set<String> selectedPlaces = new HashSet<>();
    private Set<String> selectedEvents = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);

        dbHelper = new DatabaseHelper(getContext());
        prefsHelper = new PreferencesHelper(getContext());

        moodRadioGroup = view.findViewById(R.id.moodRadioGroup);
        activitiesChipGroup = view.findViewById(R.id.activitiesChipGroup);
        placesChipGroup = view.findViewById(R.id.placesChipGroup);
        eventsChipGroup = view.findViewById(R.id.eventsChipGroup);
        saveButton = view.findViewById(R.id.saveButton);
        addActivityButton = view.findViewById(R.id.addActivityButton);
        addPlaceButton = view.findViewById(R.id.addPlaceButton);
        addEventButton = view.findViewById(R.id.addEventButton);

        loadChips();

        addActivityButton.setOnClickListener(v -> showAddDialog("actividad",
                prefsHelper.getCustomActivities(), this::loadActivitiesChips));

        addPlaceButton.setOnClickListener(v -> showAddDialog("lugar",
                prefsHelper.getCustomPlaces(), this::loadPlacesChips));

        addEventButton.setOnClickListener(v -> showAddDialog("evento",
                prefsHelper.getCustomEvents(), this::loadEventsChips));

        saveButton.setOnClickListener(v -> saveMoodEntry());

        return view;
    }

    private void loadChips() {
        loadActivitiesChips();
        loadPlacesChips();
        loadEventsChips();
    }

    private void loadActivitiesChips() {
        activitiesChipGroup.removeAllViews();
        selectedActivities.clear();

        List<String> activities = prefsHelper.getActivities();
        for (String activity : activities) {
            addChip(activitiesChipGroup, activity, selectedActivities);
        }
    }

    private void loadPlacesChips() {
        placesChipGroup.removeAllViews();
        selectedPlaces.clear();

        List<String> places = prefsHelper.getPlaces();
        for (String place : places) {
            addChip(placesChipGroup, place, selectedPlaces);
        }
    }

    private void loadEventsChips() {
        eventsChipGroup.removeAllViews();
        selectedEvents.clear();

        List<String> events = prefsHelper.getEvents();
        for (String event : events) {
            addChip(eventsChipGroup, event, selectedEvents);
        }
    }

    private void addChip(ChipGroup chipGroup, String text, Set<String> selectedSet) {
        Chip chip = new Chip(getContext());
        chip.setText(text);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(true);

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedSet.add(text);
            } else {
                selectedSet.remove(text);
            }
        });

        chipGroup.addView(chip);
    }

    private void showAddDialog(String tipo, List<String> currentList, Runnable refreshCallback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Agregar " + tipo);

        final EditText input = new EditText(getContext());
        input.setHint("Escribe el nombre del " + tipo);
        builder.setView(input);

        builder.setPositiveButton("Agregar", (dialog, which) -> {
            String newItem = input.getText().toString().trim();
            if (!newItem.isEmpty()) {
                if (!currentList.contains(newItem)) {
                    currentList.add(newItem);

                    // Guardar en preferencias
                    if (tipo.equals("actividad")) {
                        prefsHelper.saveCustomActivities(currentList);
                    } else if (tipo.equals("lugar")) {
                        prefsHelper.saveCustomPlaces(currentList);
                    } else if (tipo.equals("evento")) {
                        prefsHelper.saveCustomEvents(currentList);
                    }

                    refreshCallback.run();
                    Toast.makeText(getContext(), tipo.substring(0, 1).toUpperCase() +
                            tipo.substring(1) + " agregado", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Este " + tipo + " ya existe",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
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

        String activities = String.join(", ", selectedActivities);
        String places = String.join(", ", selectedPlaces);
        String events = String.join(", ", selectedEvents);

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
        selectedActivities.clear();
        selectedPlaces.clear();
        selectedEvents.clear();

        // Desmarcar todos los chips
        for (int i = 0; i < activitiesChipGroup.getChildCount(); i++) {
            ((Chip) activitiesChipGroup.getChildAt(i)).setChecked(false);
        }
        for (int i = 0; i < placesChipGroup.getChildCount(); i++) {
            ((Chip) placesChipGroup.getChildAt(i)).setChecked(false);
        }
        for (int i = 0; i < eventsChipGroup.getChildCount(); i++) {
            ((Chip) eventsChipGroup.getChildAt(i)).setChecked(false);
        }
    }
}