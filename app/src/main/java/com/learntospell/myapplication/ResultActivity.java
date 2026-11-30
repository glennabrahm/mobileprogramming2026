package com.learntospell.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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
    private Button btnMainLagi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        //inisialisasi view dari activity_result.xml
        progressRing = findViewById(R.id.progressRing);
        sessionChart = findViewById(R.id.sessionChart);
        textBenar = findViewById(R.id.textBenar);
        textSalah = findViewById(R.id.textSalah);
        textPredikat = findViewById(R.id.textPredikat);
        textTotal = findViewById(R.id.textTotal);
        btnMainLagi = findViewById(R.id.btnMainLagi);


        int nilai = getIntent().getIntExtra("nilai", 0);
        int skorBenar = getIntent().getIntExtra("skorBenar", 0);
        int skorSalah = getIntent().getIntExtra("skorSalah", 0);
        int total = skorBenar + skorSalah;


        // Animasikan ProgressRing dengan ValueAnimator + invalidate()
        if (progressRing != null) {
            progressRing.setProgress(nilai);
        }

        // Set Teks Statistik
        if (textBenar != null) textBenar.setText(String.valueOf(skorBenar));
        if (textSalah != null) textSalah.setText(String.valueOf(skorSalah));
        if (textTotal != null) textTotal.setText("Kamu telah menyelesaikan " + total + " soal");

        // Set Teks Predikat
        if (textPredikat != null) {
            if (nilai >= 80) {
                textPredikat.setText("Excellent!");
            } else if (nilai >= 60) {
                textPredikat.setText("Good Job!");
            } else if (nilai >= 40) {
                textPredikat.setText("Keep Practicing!");
            } else {
                textPredikat.setText("Don't Give Up!");
            }
        }

        // Muat Grafik Sesi (Elemen Graphics 2D Kedua)
        if (sessionChart != null) {
            sessionChart.setData(ambilRiwayatNilai());
        }

        // Event Klik Tombol Main Lagi
        if (btnMainLagi != null) {
            btnMainLagi.setOnClickListener(v -> finish());
        }
    }

    private ArrayList<Integer> ambilRiwayatNilai() {
        SharedPreferences prefs = getSharedPreferences("riwayat skor", MODE_PRIVATE);
        String riwayat = prefs.getString("nilai_sesi", "");
        ArrayList<Integer> daftarNilai = new ArrayList<>();

        if (riwayat.isEmpty()) {
            return daftarNilai;
        }

        String[] semuaNilai = riwayat.split(",");
        for (String n : semuaNilai) {
            try {
                daftarNilai.add(Integer.parseInt(n));
            } catch (NumberFormatException e) {
                Log.e("RiwayatSkor", "Nilai tidak valid: " + n);
            }
        }
        return daftarNilai;
    }
}