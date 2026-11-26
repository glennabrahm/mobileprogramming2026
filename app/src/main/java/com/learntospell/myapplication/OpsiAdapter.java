package com.learntospell.myapplication;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class OpsiAdapter extends RecyclerView.Adapter<OpsiAdapter.OpsiViewHolder> {

    public interface OnOpsiClickListener {
        void onOpsiClick(int position);
    }

    private final ArrayList<String> opsi = new ArrayList<>();
    private final OnOpsiClickListener listener;

    private int posisiBenar = RecyclerView.NO_POSITION;
    private int posisiDipilih = RecyclerView.NO_POSITION;
    private boolean terkunci = false;
    private int posisiAnimasi = RecyclerView.NO_POSITION;
    private boolean animasiShake = false;


    public OpsiAdapter(OnOpsiClickListener listener) {
        this.listener = listener;
    }

    public void setOpsi(List<String> opsiBaru, int posisiBenar) {
        opsi.clear();
        opsi.addAll(opsiBaru);
        this.posisiBenar = posisiBenar;
        posisiDipilih = RecyclerView.NO_POSITION;
        terkunci = false;
        posisiAnimasi = RecyclerView.NO_POSITION;
        animasiShake = false;
        notifyDataSetChanged();
    }

    public void tandaiJawaban(int posisi) {
        if (posisi < 0 || posisi >= opsi.size() || terkunci) {
            return;
        }
        posisiDipilih = posisi;
        terkunci = true;

        posisiAnimasi = posisi;
        animasiShake = posisi != posisiBenar;

        notifyItemChanged(posisi);

        if (posisi != posisiBenar
                && posisiBenar >= 0
                && posisiBenar < opsi.size()) {
            notifyItemChanged(posisiBenar);
        }
    }

    public void tandaiWaktuHabis() {
        terkunci = true;

        posisiDipilih = RecyclerView.NO_POSITION;
        posisiAnimasi = posisiBenar;
        animasiShake = false;

        if (posisiBenar >= 0 && posisiBenar < opsi.size()) {
            notifyItemChanged(posisiBenar);
        }
    }

    @NonNull
    @Override
    public OpsiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d("VocabQuiz", "onCreateViewHolder");
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_opsi, parent, false);
        return new OpsiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OpsiViewHolder holder, int position) {
        Log.d("VocabQuiz", "onBindViewHolder posisi " + position);
        holder.teksOpsi.setText(opsi.get(position));

        Context ctx = holder.itemView.getContext();
        // Reset animasi sebelumnya
        holder.batalkanAnimasi();
        boolean sudahDijawab = posisiDipilih != RecyclerView.NO_POSITION;

        if (terkunci && position == posisiBenar) {
            holder.kartu.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.opsi_benar));
        } else if (terkunci && position == posisiDipilih) {
            holder.kartu.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.opsi_salah));
        } else {
            holder.kartu.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.opsi_netral));
        }
        // Jalankan animasi pada kartu yang dipilih
        if (position == posisiAnimasi) {

            boolean jalankanShake = animasiShake;

            posisiAnimasi = RecyclerView.NO_POSITION;
            animasiShake = false;

            jalankanAnimasiFeedback(holder, jalankanShake);
        }
    }
    private void jalankanAnimasiFeedback(
            OpsiViewHolder holder,
            boolean jawabanSalah) {

        MaterialCardView kartu = holder.kartu;

        if (jawabanSalah) {

            // ANIMASI SHAKE: jawaban salah
            float jarak = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    8,
                    kartu.getResources().getDisplayMetrics()
            );

            ObjectAnimator shake = ObjectAnimator.ofFloat(
                    kartu,
                    View.TRANSLATION_X,
                    0f,
                    jarak,
                    -jarak,
                    jarak * 0.6f,
                    -jarak * 0.6f,
                    0f
            );

            shake.setDuration(350);

            holder.animasiFeedback = shake;
            shake.start();

        } else {

            // ANIMASI PULSE: jawaban benar
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(
                    kartu,
                    View.SCALE_X,
                    1f, 1.08f, 1f
            );

            ObjectAnimator scaleY = ObjectAnimator.ofFloat(
                    kartu,
                    View.SCALE_Y,
                    1f, 1.08f, 1f
            );

            AnimatorSet pulse = new AnimatorSet();

            pulse.playTogether(scaleX, scaleY);
            pulse.setDuration(260);

            holder.animasiFeedback = pulse;
            pulse.start();
        }
    }
    @Override
    public void onViewRecycled(@NonNull OpsiViewHolder holder) {
        holder.batalkanAnimasi();
        super.onViewRecycled(holder);
    }
    @Override
    public int getItemCount() {
        return opsi.size();
    }

    class OpsiViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView kartu;
        final TextView teksOpsi;
        Animator animasiFeedback;
        void batalkanAnimasi() {

            if (animasiFeedback != null) {
                animasiFeedback.cancel();
                animasiFeedback = null;
            }

            kartu.animate().cancel();

            kartu.setTranslationX(0f);
            kartu.setScaleX(1f);
            kartu.setScaleY(1f);
        }

        OpsiViewHolder(@NonNull View itemView) {
            super(itemView);
            kartu = itemView.findViewById(R.id.kartuOpsi);
            teksOpsi = itemView.findViewById(R.id.teksOpsi);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION && !terkunci) {
                        listener.onOpsiClick(pos);
                    }
                }
            });
        }
    }
}