package com.example.myapplication.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.myapplication.R;

public class ArchArtView extends View {

    private static final int MODE_SPLASH = 0;

    private Drawable art;
    private final int mode;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface marcellus;

    public ArchArtView(Context context) {
        this(context, null);
    }

    public ArchArtView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int initialMode = MODE_SPLASH;
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ArchArtView);
            try {
                initialMode = a.getInt(R.styleable.ArchArtView_archMode, MODE_SPLASH);
            } finally {
                a.recycle();
            }
        }
        mode = initialMode;

        try {
            art = ContextCompat.getDrawable(context, R.drawable.ic_arch_art);
        } catch (Exception ignored) {
            art = null;
        }

        Typeface font = null;
        if (!isInEditMode()) {
            try {
                font = ResourcesCompat.getFont(context, R.font.marcellus_regular);
            } catch (Exception ignored) {
            }
        }
        marcellus = font != null ? font : Typeface.SERIF;
        paint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (art != null) {
            art.setBounds(0, 0, w, h);
            art.draw(canvas);
        }

        // SVG "xMidYMid meet" scaling of the 300 x 440 viewBox
        float s = Math.min(w / 300f, h / 440f);
        if (s <= 0) s = 1.0f;
        float ox = (w - 300f * s) / 2f;
        float oy = (h - 440f * s) / 2f;
        canvas.save();
        canvas.translate(ox, oy);

        if (mode == MODE_SPLASH) {
            int gold = ContextCompat.getColor(getContext(), R.color.gold);
            paint.setTypeface(marcellus);
            paint.setColor(gold);
            paint.setTextSize(96f * s);
            canvas.drawText(getContext().getString(R.string.logo_letter), 150f * s, 196f * s, paint);

            paint.setColor(ContextCompat.getColor(getContext(), R.color.white));
            paint.setTextSize(46f * s);
            canvas.drawText(getContext().getString(R.string.app_name), 150f * s, 270f * s, paint);

            paint.setTypeface(Typeface.SANS_SERIF);
            paint.setColor(gold);
            paint.setTextSize(13f * s);
            canvas.drawText(getContext().getString(R.string.tagline), 150f * s, 304f * s, paint);
        } else {
            paint.setTypeface(Typeface.DEFAULT);
            paint.setColor(ContextCompat.getColor(getContext(), R.color.gold));
            paint.setTextSize(140f * s);
            canvas.drawText("✓", 150f * s, 290f * s, paint);
        }
        canvas.restore();
    }
}