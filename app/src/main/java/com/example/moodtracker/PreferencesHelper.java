package com.example.moodtracker;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PreferencesHelper {
    private static final String PREFS_NAME = "MoodTrackerPrefs";
    private static final String KEY_CUSTOM_ACTIVITIES = "custom_activities";
    private static final String KEY_CUSTOM_PLACES = "custom_places";
    private static final String KEY_CUSTOM_EVENTS = "custom_events";

    private SharedPreferences prefs;
    private Gson gson;

    // Listas predefinidas
    private static final List<String> DEFAULT_ACTIVITIES = Arrays.asList(
            "Ejercicio", "Trabajo", "Estudio", "Lectura", "Meditación",
            "Cocinar", "Ver TV", "Videojuegos", "Pasear", "Dormir"
    );

    private static final List<String> DEFAULT_PLACES = Arrays.asList(
            "Casa", "Trabajo", "Escuela", "Gimnasio", "Parque",
            "Restaurante", "Centro comercial", "Biblioteca", "Cine", "Cafetería"
    );

    private static final List<String> DEFAULT_EVENTS = Arrays.asList(
            "Reunión familiar", "Reunión con amigos", "Cita médica", "Examen",
            "Entrevista", "Fiesta", "Cumpleaños", "Viaje", "Presentación", "Ninguno"
    );

    public PreferencesHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Obtener actividades (predefinidas + personalizadas)
    public List<String> getActivities() {
        List<String> activities = new ArrayList<>(DEFAULT_ACTIVITIES);
        activities.addAll(getCustomActivities());
        return activities;
    }

    // Obtener lugares (predefinidos + personalizados)
    public List<String> getPlaces() {
        List<String> places = new ArrayList<>(DEFAULT_PLACES);
        places.addAll(getCustomPlaces());
        return places;
    }

    // Obtener eventos (predefinidos + personalizados)
    public List<String> getEvents() {
        List<String> events = new ArrayList<>(DEFAULT_EVENTS);
        events.addAll(getCustomEvents());
        return events;
    }

    // Obtener solo actividades personalizadas
    public List<String> getCustomActivities() {
        return getListFromPrefs(KEY_CUSTOM_ACTIVITIES);
    }

    // Obtener solo lugares personalizados
    public List<String> getCustomPlaces() {
        return getListFromPrefs(KEY_CUSTOM_PLACES);
    }

    // Obtener solo eventos personalizados
    public List<String> getCustomEvents() {
        return getListFromPrefs(KEY_CUSTOM_EVENTS);
    }

    // Guardar actividades personalizadas
    public void saveCustomActivities(List<String> activities) {
        saveListToPrefs(KEY_CUSTOM_ACTIVITIES, activities);
    }

    // Guardar lugares personalizados
    public void saveCustomPlaces(List<String> places) {
        saveListToPrefs(KEY_CUSTOM_PLACES, places);
    }

    // Guardar eventos personalizados
    public void saveCustomEvents(List<String> events) {
        saveListToPrefs(KEY_CUSTOM_EVENTS, events);
    }

    // Métodos auxiliares para trabajar con SharedPreferences
    private List<String> getListFromPrefs(String key) {
        String json = prefs.getString(key, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<String>>(){}.getType();
        return gson.fromJson(json, type);
    }

    private void saveListToPrefs(String key, List<String> list) {
        String json = gson.toJson(list);
        prefs.edit().putString(key, json).apply();
    }
}