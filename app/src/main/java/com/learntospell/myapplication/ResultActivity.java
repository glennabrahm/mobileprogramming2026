package com.learntospell.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    private SessionChartView sessionChart;
    private ProgressRingView progressRing;
    private TextView textBenar;
    private TextView textSalah;
    private TextView textPredikat;
    private TextView textTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        sessionChart = findViewById(R.id.sessionChart);
        sessionChart.setData(ambilRiwayatNilai());
        int nilai = getIntent().getIntExtra("nilai", 0);
        int skorBenar = getIntent().getIntExtra("skorBenar", 0);
        int skorSalah = getIntent().getIntExtra("skorSalah", 0);

        textBenar = findViewById(R.id.textBenar);
        textSalah = findViewById(R.id.textSalah);
        textPredikat = findViewById(R.id.textPredikat);
        textTotal = findViewById(R.id.textTotal);

        textBenar.setText(String.valueOf(skorBenar));
        textSalah.setText(String.valueOf(skorSalah));

        if (nilai >= 90) {
            textPredikat.setText("Excellent!");
        } else if (nilai >= 75) {
            textPredikat.setText("Good Job!");
        } else if (nilai >= 60) {
            textPredikat.setText("Keep Practicing!");
        } else {
            textPredikat.setText("Don't Give Up!");
        }

        textTotal.setText("Kamu telah menyelesaikan 10 soal");
    }

    private ArrayList<Integer> ambilRiwayatNilai() {
        SharedPreferences prefs = getSharedPreferences("riwayat skor", MODE_PRIVATE);
        String riwayat = prefs.getString("nilai_sesi", "");

        ArrayList<Integer> daftarNilai = new ArrayList<>();

        if (riwayat.isEmpty()) {
            return daftarNilai;
        }

        String[] semuaNilai = riwayat.split(",");

        for (String nilai : semuaNilai) {
            try {
                daftarNilai.add(Integer.parseInt(nilai));
            } catch (NumberFormatException e) {
                Log.e("RiwayatSkor", "Nilai tidak valid: " + nilai);
            }
        }

        return daftarNilai;
    }
}
