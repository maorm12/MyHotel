package com.example.myhotel;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateOvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

public class Splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // קישור האלמנטים מה-XML
        ImageView logo = findViewById(R.id.myImageView);
        TextView brandName = findViewById(R.id.tvBrandName);
        View progressBar = findViewById(R.id.progressBar);

        // --- התחלת האנימציות המשוגעות ---

        // 1. אנימציה ללוגו: מופיע מכלום, גדל מעבר לגודלו המקורי וחוזר (Bounce Effect)
        logo.setAlpha(0f);
        logo.setScaleX(0.5f);
        logo.setScaleY(0.5f);
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1200)
                .setInterpolator(new AnticipateOvershootInterpolator())
                .start();

        // 2. אנימציה לשם המותג: מחליק מלמטה למעלה עם דהייה (Fade In)
        brandName.setAlpha(0f);
        brandName.setTranslationY(50f);
        brandName.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1000)
                .setStartDelay(500) // מתחיל קצת אחרי הלוגו
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // 3. אנימציה ל-ProgressBar: מופיע בנחת בסוף
        progressBar.setAlpha(0f);
        progressBar.animate()
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(1000)
                .start();

        // תהליכון המעבר למסך הבא (השארתי את הלוגיקה שלך עם תיקון קטן ל-Handler - מומלץ יותר ב-Android)
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(Splash.this, MainActivity.class);
                startActivity(intent);
                finish();
                // הוספת אנימציית מעבר חלקה בין המסכים
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        }, 4500); //  זמן
    }
}