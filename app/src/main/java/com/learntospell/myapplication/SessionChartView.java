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

    private Paint paint = new Paint (Paint.ANTI_ALIAS_FLAG);

    public SessionChartView (Context context) {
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

    }
}
