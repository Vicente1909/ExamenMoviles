package com.example.moodtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "MoodTracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MOOD = "mood_entries";
    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_MOOD_LEVEL = "mood_level";
    private static final String COL_ACTIVITIES = "activities";
    private static final String COL_PLACES = "places";
    private static final String COL_EVENTS = "events";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_MOOD + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DATE + " TEXT, " +
                COL_MOOD_LEVEL + " INTEGER, " +
                COL_ACTIVITIES + " TEXT, " +
                COL_PLACES + " TEXT, " +
                COL_EVENTS + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOOD);
        onCreate(db);
    }

    public long insertMoodEntry(MoodEntry entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DATE, entry.getDate());
        values.put(COL_MOOD_LEVEL, entry.getMoodLevel());
        values.put(COL_ACTIVITIES, entry.getActivities());
        values.put(COL_PLACES, entry.getPlaces());
        values.put(COL_EVENTS, entry.getEvents());

        long result = db.insert(TABLE_MOOD, null, values);
        db.close();
        return result;
    }

    public List<MoodEntry> getAllMoodEntries() {
        List<MoodEntry> entries = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MOOD +
                " ORDER BY " + COL_DATE + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                MoodEntry entry = new MoodEntry(
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                );
                entries.add(entry);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return entries;
    }

    public Map<String, Float> getMoodAverageByPeriod(String period) {
        Map<String, Float> averages = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String groupBy = "";
        int daysBack = 0;

        switch (period) {
            case "day":
                groupBy = "strftime('%Y-%m-%d', " + COL_DATE + ")";
                daysBack = 7;
                break;
            case "week":
                groupBy = "strftime('%Y-W%W', " + COL_DATE + ")";
                daysBack = 56;
                break;
            case "month":
                groupBy = "strftime('%Y-%m', " + COL_DATE + ")";
                daysBack = 180;
                break;
        }

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -daysBack);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String dateLimit = sdf.format(cal.getTime());

        String query = "SELECT " + groupBy + " as period, AVG(" + COL_MOOD_LEVEL +
                ") as avg_mood FROM " + TABLE_MOOD +
                " WHERE date(substr(" + COL_DATE + ", 1, 10)) >= date('" + dateLimit + "')" +
                " GROUP BY period ORDER BY period";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String periodLabel = cursor.getString(0);
                float average = cursor.getFloat(1);
                averages.put(periodLabel, average);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return averages;
    }

    public Map<String, Integer> getMoodDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("Bajo", 0);
        distribution.put("Neutral", 0);
        distribution.put("Alto", 0);

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_MOOD_LEVEL + ", COUNT(*) FROM " +
                TABLE_MOOD + " GROUP BY " + COL_MOOD_LEVEL, null);

        if (cursor.moveToFirst()) {
            do {
                int moodLevel = cursor.getInt(0);
                int count = cursor.getInt(1);

                switch (moodLevel) {
                    case 1:
                        distribution.put("Bajo", count);
                        break;
                    case 2:
                        distribution.put("Neutral", count);
                        break;
                    case 3:
                        distribution.put("Alto", count);
                        break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return distribution;
    }

    public Map<String, Integer> getMoodDistributionByItem(String columnName, String item) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("Bajo", 0);
        distribution.put("Neutral", 0);
        distribution.put("Alto", 0);

        SQLiteDatabase db = this.getReadableDatabase();

        // Buscar registros donde la columna contenga el item
        String query = "SELECT " + COL_MOOD_LEVEL + ", COUNT(*) FROM " + TABLE_MOOD +
                " WHERE " + columnName + " LIKE ? GROUP BY " + COL_MOOD_LEVEL;

        Cursor cursor = db.rawQuery(query, new String[]{"%" + item + "%"});

        if (cursor.moveToFirst()) {
            do {
                int moodLevel = cursor.getInt(0);
                int count = cursor.getInt(1);

                switch (moodLevel) {
                    case 1:
                        distribution.put("Bajo", count);
                        break;
                    case 2:
                        distribution.put("Neutral", count);
                        break;
                    case 3:
                        distribution.put("Alto", count);
                        break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return distribution;
    }

    public List<String> getAllUniqueActivities() {
        return getUniqueItemsFromColumn(COL_ACTIVITIES);
    }

    public List<String> getAllUniquePlaces() {
        return getUniqueItemsFromColumn(COL_PLACES);
    }

    public List<String> getAllUniqueEvents() {
        return getUniqueItemsFromColumn(COL_EVENTS);
    }

    private List<String> getUniqueItemsFromColumn(String columnName) {
        List<String> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT DISTINCT " + columnName + " FROM " +
                TABLE_MOOD + " WHERE " + columnName + " != '' AND " +
                columnName + " IS NOT NULL", null);

        if (cursor.moveToFirst()) {
            do {
                String value = cursor.getString(0);
                // Separar por comas y agregar cada item individualmente
                if (value != null && !value.isEmpty()) {
                    String[] parts = value.split(",");
                    for (String part : parts) {
                        String trimmed = part.trim();
                        if (!trimmed.isEmpty() && !items.contains(trimmed)) {
                            items.add(trimmed);
                        }
                    }
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return items;
    }
}