package com.example.myhotel;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    // מעבר למסך אודות
    public void about(View view) {
        Intent iAbout = new Intent(this, AboutUs.class);
        startActivity(iAbout);
    }

    // מעבר למסך הרשמה
    public void goReg(View view) {
        Intent goRegister = new Intent(this, Register.class);
        startActivity(goRegister);
    }

    // מעבר למסך התחברות
    public void goLog(View view) {
        Intent goLogin = new Intent(this, Login.class);
        startActivity(goLogin);
    }
}