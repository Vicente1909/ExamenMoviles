package com.example.moodtracker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AnalysisFragment extends Fragment {
    private BarChart barChart;
    private PieChart pieChart;
    private Button btnDay, btnWeek, btnMonth;
    private Spinner categorySpinner, itemSpinner;
    private DatabaseHelper dbHelper;

    private String currentCategory = "Actividades";
    private String currentItem = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analysis, container, false);

        dbHelper = new DatabaseHelper(getContext());

        barChart = view.findViewById(R.id.barChart);
        pieChart = view.findViewById(R.id.pieChart);
        btnDay = view.findViewById(R.id.btnDay);
        btnWeek = view.findViewById(R.id.btnWeek);
        btnMonth = view.findViewById(R.id.btnMonth);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        itemSpinner = view.findViewById(R.id.itemSpinner);

        btnDay.setOnClickListener(v -> updateBarChart("day"));
        btnWeek.setOnClickListener(v -> updateBarChart("week"));
        btnMonth.setOnClickListener(v -> updateBarChart("month"));

        setupCategorySpinner();
        updateBarChart("week");

        return view;
    }

    private void setupCategorySpinner() {
        List<String> categories = new ArrayList<>();
        categories.add("Actividades");
        categories.add("Lugares");
        categories.add("Eventos");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories.get(position);
                updateItemSpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateItemSpinner() {
        List<String> items = new ArrayList<>();
        items.add("Todos");

        switch (currentCategory) {
            case "Actividades":
                items.addAll(dbHelper.getAllUniqueActivities());
                break;
            case "Lugares":
                items.addAll(dbHelper.getAllUniquePlaces());
                break;
            case "Eventos":
                items.addAll(dbHelper.getAllUniqueEvents());
                break;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                items
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        itemSpinner.setAdapter(adapter);

        itemSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentItem = items.get(position);
                updatePieChart();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateBarChart(String period) {
        Map<String, Float> data = dbHelper.getMoodAverageByPeriod(period);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, Float> entry : data.entrySet()) {
            entries.add(new BarEntry(index++, entry.getValue()));
            labels.add(entry.getKey());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Promedio de Ánimo");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);

        barChart.getDescription().setText("Promedio de Estado de Ánimo");
        barChart.getDescription().setTextSize(14f);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(3f);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void updatePieChart() {
        Map<String, Integer> distribution;

        if (currentItem.equals("Todos")) {
            distribution = dbHelper.getMoodDistribution();
        } else {
            String columnName = "";
            switch (currentCategory) {
                case "Actividades":
                    columnName = "activities";
                    break;
                case "Lugares":
                    columnName = "places";
                    break;
                case "Eventos":
                    columnName = "events";
                    break;
            }
            distribution = dbHelper.getMoodDistributionByItem(columnName, currentItem);
        }

        ArrayList<PieEntry> entries = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            if (entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            }
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No hay datos para mostrar");
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Distribución de Estados");

        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.rgb(255, 87, 34));  // Bajo - Naranja/Rojo
        colors.add(Color.rgb(255, 193, 7));   // Neutral - Amarillo
        colors.add(Color.rgb(76, 175, 80));   // Alto - Verde

        dataSet.setColors(colors);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);

        String title = currentItem.equals("Todos")
                ? "Distribución de Estados de Ánimo"
                : "Estados de Ánimo: " + currentItem;
        pieChart.getDescription().setText(title);
        pieChart.getDescription().setTextSize(14f);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }
}