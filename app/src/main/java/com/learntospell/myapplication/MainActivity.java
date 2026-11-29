package com.learntospell.myapplication;
//tes push git
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Scanner;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private HashMap<String, String> kamusEasy, kamusMedium, kamusDifficult, kamus;
    private ArrayList<String> kataEasy, kataMedium, kataDifficult, kata;
    int JUMLAH_OPSI = 5;
    private int JUMLAH_SOAL = 10;
    private int soalKe = 0;

    private RecyclerView rvOpsi;
    private OpsiAdapter adapter;
    private String soal;
    private ArrayList<String> opsiJawaban;
    private static final String TAG_LC = "Lifecycle";
    private TextView textSkor;
    private ProgressBar progressSoal;
    private TextView textProgressSoal;
    private int skorBenar = 0;
    private int skorSalah = 0;

    private static final String TAG_TIMER = "Timer";
    private static final long DURASI_SOAL = 15000;

    private TextView textWaktu;
    private RadioGroup radioGroupLevel;
    private CountDownTimer timer;
    private long sisaMs = DURASI_SOAL;
    private boolean sudahDijawab = false;
    private static final String KEY_SKOR_BENAR = "skor_benar";
    private static final String KEY_SKOR_SALAH = "skor_salah";
    private static final String KEY_SOAL = "soal";
    private static final String KEY_OPSI = "opsi";
    private static final String KEY_SISA_MS = "sisa_ms";
    private static final String KEY_LEVEL = "level";
    private SessionChartView sessionChart;

    private final Handler handler = new Handler(Looper.getMainLooper());
    // Dialog feedback
    private Dialog dialogFeedback;
    ;

    // Runnable untuk menutup popup otomatis
    private Runnable dismissFeedbackRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        progressSoal = findViewById(R.id.progressSoal);
        textProgressSoal = findViewById(R.id.textProgressSoal);
        Log.d(TAG_LC, "onCreate, savedInstanceState " + (savedInstanceState == null ? "null" : "ada"));


        // pilihLevel(radioGroupLevel.getCheckedRadioButtonId());


        rvOpsi = findViewById(R.id.opsi);
        rvOpsi.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OpsiAdapter(new OpsiAdapter.OnOpsiClickListener() {
            @Override
            public void onOpsiClick(int position) {
                periksaJawaban(position);
                Log.d("VocabQuiz", "Opsi diklik: posisi " + position);
            }
        });
        rvOpsi.setAdapter(adapter);
        Button tombolBerikutnya = findViewById(R.id.tombolBerikutnya);
        tombolBerikutnya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                letsPlay();
            }
        });

        kamus = new HashMap<>();
        kata = new ArrayList<>();

        kamusEasy = new HashMap<>();
        kataEasy = new ArrayList<>();
        kamusMedium = new HashMap<>();
        kataMedium = new ArrayList<>();
        kamusDifficult = new HashMap<>();
        kataDifficult = new ArrayList<>();

        readFromFile(R.raw.vocab_easy, kamusEasy, kataEasy);
        readFromFile(R.raw.vocab_medium, kamusMedium, kataMedium);
        readFromFile(R.raw.vocab_difficult, kamusDifficult, kataDifficult);
        kamus = kamusEasy;
        kata = kataEasy;
        textSkor = findViewById(R.id.skor);
        updateSkor();
        textWaktu = findViewById(R.id.waktu);

        radioGroupLevel = findViewById(R.id.radioGroupLevel);


        radioGroupLevel.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                pilihLevel(checkedId);
                mulaiSesiBaru();
            }
        });

        if (savedInstanceState != null)
            Log.d(TAG_LC, "onCreate, Grouplevel " + savedInstanceState.getInt(KEY_LEVEL));


        if (savedInstanceState != null) {
            skorBenar = savedInstanceState.getInt(KEY_SKOR_BENAR);
            skorSalah = savedInstanceState.getInt(KEY_SKOR_SALAH);
            radioGroupLevel.check(savedInstanceState.getInt(KEY_LEVEL));
            updateSkor();

        }


        letsPlay();
    }

    private void updateProgressSoal(){
        int nomorSoal = soalKe;

        progressSoal.setMax(JUMLAH_SOAL);
        progressSoal.setProgress(nomorSoal);

        textProgressSoal.setText(
                "Soal " + nomorSoal + " dari " + JUMLAH_SOAL
        );
    }
    private String kodeLevel() {
        int id = radioGroupLevel.getCheckedRadioButtonId();
        if (id == R.id.radioEasy) return "Easy";
        if (id == R.id.radioMedium) return "Medium";
        return "Hard";

    }
    private void mulaiSesiBaru() {
        soalKe=0;
        skorBenar = 0;
        skorSalah = 0;
        letsPlay();
    }

    private void selesaiSesi() {
        hentikanTimer();
        sudahDijawab = true;
        tampilkanRingkasan();

    }

    private void simpanNilaiSesi(int nilai) {
        SharedPreferences prefs = getSharedPreferences("riwayat skor", MODE_PRIVATE);

        String riwayat = prefs.getString("nilai_sesi", "");

        if (!riwayat.isEmpty()) {
            riwayat += ",";
        }

        riwayat += nilai;

        String[] semuaNilai = riwayat.split(",");

        // simpan max 5 sesi terakhir
        if (semuaNilai.length > 5) {
            StringBuilder nilaiTerakhir = new StringBuilder();

            for (int i = semuaNilai.length - 5; i < semuaNilai.length; i++) {

                if (nilaiTerakhir.length() > 0) {
                    nilaiTerakhir.append(",");
                }
                nilaiTerakhir.append(semuaNilai[i]);
            }

            riwayat = nilaiTerakhir.toString();
        }

        prefs.edit().putString("nilai_sesi", riwayat).apply();
    }

    private ArrayList<Integer> ambilRiwayatNilai(){
        SharedPreferences prefs = getSharedPreferences("riwayat skor", MODE_PRIVATE);
        String riwayat = prefs.getString("nilai_sesi", "");

        ArrayList<Integer> daftarNilai = new ArrayList<>();

        if(riwayat.isEmpty()) return daftarNilai;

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

    private void tampilkanRingkasan() {
        int nilai = skorBenar * 100 / JUMLAH_SOAL;

        Intent intent = new Intent(MainActivity.this, ResultActivity.class);

        intent.putExtra("nilai", nilai);
        intent.putExtra("skorBenar", skorBenar);
        intent.putExtra("skorSalah", skorSalah);

        startActivity(intent);

        simpanNilaiSesi(nilai);
        Log.d("RiwayatSkor", "Data: " + ambilRiwayatNilai());
        new AlertDialog.Builder(this)
                .setTitle("sesi selesai")
                .setMessage("level" + kodeLevel()+"Nilai: " + nilai)
                .setPositiveButton("Mau main lagi", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mulaiSesiBaru();
                    }
                }).show();
    }

    private void pilihLevel(int checkedId) {
        if (checkedId == R.id.radioEasy) {
            kamus = kamusEasy;
            kata = kataEasy;
        } else if (checkedId == R.id.radioMedium) {
            kamus = kamusMedium;
            kata = kataMedium;
        } else if (checkedId == R.id.radioDifficult) {
            kamus = kamusDifficult;
            kata = kataDifficult;
        }

    }


    private void letsPlay() {

        if (soalKe >= JUMLAH_SOAL) {
            selesaiSesi();
            return;
        }
            soalKe++;
            updateProgressSoal();

            sudahDijawab = false;
            updateSkor();

            opsiJawaban = new ArrayList<>();
            soal = null;

            ArrayList<String> acak = new ArrayList<>(kata);
            Collections.shuffle(acak);
            soal = acak.get(0);

            for (int i = 0; i < JUMLAH_OPSI; i++) {
                opsiJawaban.add(kamus.get(acak.get(i)));
            }
            Collections.shuffle(opsiJawaban);

            TextView textSoal = findViewById(R.id.vocab);
            textSoal.setText(soal);
            // adapter.setOpsi(opsiJawaban);
            adapter.setOpsi(opsiJawaban, opsiJawaban.indexOf(kamus.get(soal)));

            sisaMs = DURASI_SOAL;
            mulaiTimer(sisaMs);
        }



        private void periksaJawaban ( int position){

            if (sudahDijawab) return;
            sudahDijawab=true;

            hentikanTimer();
            adapter.tandaiJawaban(position);
            String benar = kamus.get(soal);
            String diklik = opsiJawaban.get(position);
            if (diklik.equals(benar)) {
                skorBenar++;
                // Tampilkan popup benar
                tampilkanPopupFeedback(
                        true,
                        "Jawaban Benar!",
                        "Bagus sekali!"
                );
            } else {
                skorSalah++;
                // Tampilkan popup salah
                tampilkanPopupFeedback(
                        false,
                        "Jawaban Salah!",
                        "Tetap semangat!"
                );
            }
            updateSkor();
        }
    private void tampilkanPopupFeedback(
            boolean benar,
            String judul,
            String pesan) {

        // Batalkan jadwal penutupan popup sebelumnya
        if (dismissFeedbackRunnable != null) {
            handler.removeCallbacks(dismissFeedbackRunnable);
            dismissFeedbackRunnable = null;
        }

        // Tutup popup sebelumnya apabila masih terbuka
        if (dialogFeedback != null && dialogFeedback.isShowing()) {
            dialogFeedback.dismiss();
        }

        // Buat dialog baru
        Dialog dialog = new Dialog(this);

        dialogFeedback = dialog;

        // Hubungkan dengan layout XML
        dialog.setContentView(R.layout.dialog_feedback);

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        // Ambil komponen dari XML
        MaterialCardView feedbackCard =
                dialog.findViewById(R.id.feedbackCard);

        TextView feedbackIcon =
                dialog.findViewById(R.id.feedbackIcon);

        TextView feedbackTitle =
                dialog.findViewById(R.id.feedbackTitle);

        TextView feedbackMessage =
                dialog.findViewById(R.id.feedbackMessage);


        // Atur tampilan berdasarkan jawaban
        if (benar) {

            feedbackCard.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.feedback_benar_bg)
            );

            feedbackIcon.setText("✓");

            feedbackIcon.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_benar)
            );

            feedbackTitle.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_benar)
            );

            feedbackMessage.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_benar)
            );

        } else {

            feedbackCard.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.feedback_salah_bg)
            );

            feedbackIcon.setText("✕");

            feedbackIcon.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_salah)
            );

            feedbackTitle.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_salah)
            );

            feedbackMessage.setTextColor(
                    ContextCompat.getColor(this, R.color.feedback_salah)
            );
        }


        // Atur tulisan popup
        feedbackTitle.setText(judul);
        feedbackMessage.setText(pesan);


        // Tampilkan dialog
        dialog.show();


        // Atur posisi dan ukuran popup
        Window window = dialog.getWindow();

        if (window != null) {

            window.setBackgroundDrawable(
                    new ColorDrawable(android.graphics.Color.TRANSPARENT)
            );

            int lebarPopup = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.80f
            );

            window.setLayout(
                    lebarPopup,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            window.setGravity(Gravity.CENTER);

            WindowManager.LayoutParams params = window.getAttributes();

            params.dimAmount = 0.45f;

            window.addFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );

            window.setAttributes(params);
        }


        // Animasi popup: fade in dan zoom
        feedbackCard.setAlpha(0f);
        feedbackCard.setScaleX(0.85f);
        feedbackCard.setScaleY(0.85f);

        feedbackCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .start();


        // Tutup popup otomatis setelah 1,8 detik
        dismissFeedbackRunnable = new Runnable() {
            @Override
            public void run() {

                if (dialog.isShowing()) {
                    dialog.dismiss();
                }

                if (dialogFeedback == dialog) {
                    dialogFeedback = null;
                }

                dismissFeedbackRunnable = null;
            }
        };

        handler.postDelayed(dismissFeedbackRunnable, 1800L);
    }

        private void readFromFile ( int resourceId, HashMap<
        String, String > kamus, ArrayList < String > kata){
            Scanner scan = new Scanner(getResources().openRawResource(resourceId));
            while (scan.hasNextLine()) {
                String[] t = scan.nextLine().split("\t");
                if (t.length >= 2) {
                    kamus.put(t[0].trim(), t[1].trim());
                    kata.add(t[0].trim());
                }
            }
            scan.close();
        }

        private void updateSkor () {
            textSkor.setText("Soal no: "+ soalKe +"Benar:" + skorBenar + "  Salah: " + skorSalah);
        }

        private void mulaiTimer ( long durasi){
            hentikanTimer();
            timer = new CountDownTimer(durasi, 1000) {
                @Override
                public void onTick(long ms) {
                    sisaMs = ms;
                    textWaktu.setText((ms + 999) / 1000 + " detik");
                    Log.d(TAG_TIMER, "tick " + (ms + 999) / 1000
                            + " dari activity " + Integer.toHexString(MainActivity.this.hashCode()));
                }

                @Override
                public void onFinish() {
                    sisaMs = 0;
                    textWaktu.setText("0 detik");
                    waktuHabis();
                }
            }.start();
        }

        private void hentikanTimer () {
            if (timer != null) {
                timer.cancel();
                timer = null;
            }
        }

        private void waktuHabis () {
            if(sudahDijawab) return;
            sudahDijawab=true;

            skorSalah++;
            updateSkor();
            adapter.tandaiWaktuHabis();
            tampilkanPopupFeedback(
                    false,
                    "Waktu Habis!",
                    "Jawaban benar sudah ditandai hijau."
            );
        }

        @Override
        protected void onStart () {
            super.onStart();
            Log.d(TAG_LC, "onStart");
        }

        @Override
        protected void onRestart () {
            super.onRestart();
            Log.d(TAG_LC, "onRestart");
        }

        @Override
        protected void onResume () {
            super.onResume();
            Log.d(TAG_LC, "onResume");
            if (!sudahDijawab && sisaMs > 0) {
                mulaiTimer(sisaMs);
            }
        }

        @Override
        protected void onPause () {
            super.onPause();
            Log.d(TAG_LC, "onPause");
            hentikanTimer();
        }

        @Override
        protected void onStop () {
            super.onStop();
            Log.d(TAG_LC, "onStop");
        }

        @Override
        protected void onDestroy () {
            // Batalkan jadwal popup
            if (dismissFeedbackRunnable != null) {
                handler.removeCallbacks(dismissFeedbackRunnable);
            }

            // Tutup dialog apabila masih terbuka
            if (dialogFeedback != null && dialogFeedback.isShowing()) {
                dialogFeedback.dismiss();
            }

            dialogFeedback = null;

            super.onDestroy();
            Log.d(TAG_LC, "onDestroy, isFinishing=" + isFinishing()
                    + ", isChangingConfigurations=" + isChangingConfigurations());
        }

        @Override
        protected void onSaveInstanceState (@NonNull Bundle outState){
            super.onSaveInstanceState(outState);
            outState.putInt(KEY_SKOR_BENAR, skorBenar);
            outState.putInt(KEY_SKOR_SALAH, skorSalah);

            outState.putString(KEY_SOAL, soal);
            outState.putStringArrayList(KEY_OPSI, opsiJawaban);
            outState.putLong(KEY_SISA_MS, sisaMs);
            outState.putInt(KEY_LEVEL, radioGroupLevel.getCheckedRadioButtonId());
            Log.d(TAG_LC, "onSaveInstanceState, skor=" + skorBenar + "/" + skorSalah
                    + radioGroupLevel.getCheckedRadioButtonId());
        }
    }


