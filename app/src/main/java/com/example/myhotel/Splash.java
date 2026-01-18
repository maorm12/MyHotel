package com.example.myhotel;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;

public class Splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // יצירת תהליכון (Thread) להמתנה של 3 שניות
        Thread mSplashThread = new Thread() {
            @Override
            public void run() {
                try {
                    sleep(3000); // המתנה של 3 שניות
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                } finally {
                    // סגירת מסך הפתיחה ומעבר למסך הראשי
                    finish();
                    Intent intent = new Intent(Splash.this, MainActivity.class);
                    startActivity(intent);
                }
            }
        };
        mSplashThread.start();
    }
}