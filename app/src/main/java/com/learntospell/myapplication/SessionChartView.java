package com.learntospell.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class SessionChartView extends View {

    private ArrayList<Integer> nilaiSesi = new ArrayList<>();

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint garisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint teksPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SessionChartView(Context context) {
        super(context);
    }

    public SessionChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void setData(ArrayList<Integer> data) {
        nilaiSesi = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float kiri = 60;
        float atas = 30;
        float kanan = getWidth() - 30;
        float bawah = getHeight() - 50;

        //pengaturan garis
        garisPaint.setColor(0xFF999999);
        garisPaint.setStrokeWidth(3);
        garisPaint.setStyle(Paint.Style.STROKE);

        // Sumbu Y
        canvas.drawLine(kiri, atas, kiri, bawah, garisPaint);
        // Sumbu X
        canvas.drawLine(kiri, bawah, kanan, bawah, garisPaint);

        //Skala dan garis bantu grafik
        teksPaint.setColor(0xFF555555);
        teksPaint.setTextSize(24);
        teksPaint.setTextAlign(Paint.Align.RIGHT);

        garisPaint.setColor(0xFFDDDDDD);
        garisPaint.setStrokeWidth(1);
        garisPaint.setStyle(Paint.Style.STROKE);

        for (int nilai = 0; nilai <= 100; nilai += 20) {

            float y = bawah - (nilai / 100f) * (bawah - atas);

            //Angka skala di sebelah kiri
            canvas.drawText(String.valueOf(nilai), kiri - 10, y + 8, teksPaint);

            //garis bantu di sebelah kiri
            canvas.drawLine(kiri, y, kanan, y, garisPaint);
        }


        //label sumbu X
        teksPaint.setColor(0xFF333333);
        teksPaint.setTextSize(28);
        teksPaint.setTextAlign(Paint.Align.CENTER);

        canvas.drawText("Sesi", (kiri + kanan) / 2, getHeight() - 5, teksPaint);

        //label sumbu Y
        canvas.save();
        canvas.rotate(-90, 20, (atas + bawah) / 2);
        teksPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Nilai", 20, (atas + bawah) / 2, teksPaint);
        canvas.restore();


        if (nilaiSesi == null || nilaiSesi.size() < 2) {
            return;
        }


        float jarakX = (kanan - kiri) / (nilaiSesi.size() - 1);

        //pengaturan garis grafik
        garisPaint.setColor(0xFF6B4FA1);
        garisPaint.setStrokeWidth(5);
        garisPaint.setStyle(Paint.Style.STROKE);

        // gambar garis yang menghubungkan nilai sesi
        for (int i = 0; i < nilaiSesi.size() - 1; i++) {


            float x1 = kiri + i * jarakX;
            float x2 = kiri + (i + 1) * jarakX;

            float y1 = bawah - (nilaiSesi.get(i) / 100f) * (bawah - atas);
            float y2 = bawah - (nilaiSesi.get(i + 1) / 100f) * (bawah - atas);

            canvas.drawLine(x1, y1, x2, y2, garisPaint);
        }

        // Gambar titik pada setiap nilai sesi
        garisPaint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < nilaiSesi.size(); i++) {

            float x = kiri + i * jarakX;

            float y = bawah - (nilaiSesi.get(i) / 100f) * (bawah - atas);

            canvas.drawCircle(x, y, 8, garisPaint);
        }

        // label di titik grafik
        teksPaint.setColor(0xFF333333);
        teksPaint.setTextSize(30);
        teksPaint.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < nilaiSesi.size(); i++) {

            float x = kiri + i * jarakX;

            float y = bawah - (nilaiSesi.get(i) / 100f) * (bawah - atas);

            // jika nilai tinggi, label diletakkan  di bawah titik
            float posisiLabel;

            if (nilaiSesi.get(i) >= 90) {
                posisiLabel = y + 30;
            } else {
                posisiLabel = y - 15;
            }

            canvas.drawText(String.valueOf(nilaiSesi.get(i)), x , posisiLabel, teksPaint);

        }

        //label nomor sesi di bawah sumbu X
        teksPaint.setTextSize(22);
        teksPaint.setColor(0xFF555555);

        for (int i = 0; i < nilaiSesi.size(); i++) {

            float x = kiri + i * jarakX;

            canvas.drawText(String.valueOf(i + 1), x, bawah + 25, teksPaint);

        }
    }
}
