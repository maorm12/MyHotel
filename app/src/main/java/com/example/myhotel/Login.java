package com.example.myhotel;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity { // שים לב: אם לקובץ שלך קוראים LoginActivity, שנה את השם פה בהתאם

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private FirebaseAuth mAuth;

    public static final String MyPREFERENCES = "MyPrefs";
    SharedPreferences sharedpreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        sharedpreferences = getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);


        // 1. חיבור למסד הנתונים של פיירבייס
        mAuth = FirebaseAuth.getInstance();

        // 2. חיבור לרכיבים בעיצוב
        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        String email2=sharedpreferences.getString("email","");
        String pass2=sharedpreferences.getString("password","");
        etEmail.setText(email2);
        etPassword.setText(pass2);



        // 3. מה קורה כשלוחצים על כפתור התחברות
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // 4. מה קורה כשלוחצים על "הירשם כאן" - מעבר למסך הרשמה
        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Login.this, Register.class);
                startActivity(intent);
                finish(); // סוגר את המסך הזה כדי שלא יחזור אליו בלחיצה על "חזור"
            }
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // בדיקה שהשדות לא ריקים
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("נא להזין אימייל");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("נא להזין סיסמה");
            return;
        }

        // שליחת הפקודה לפיירבייס: "תבדוק אם הוא קיים"
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // התחברות הצליחה!
                            Toast.makeText(Login.this, "התחברת בהצלחה!", Toast.LENGTH_SHORT).show();

                            SharedPreferences.Editor editor = sharedpreferences.edit();
                            editor.putString("email", email);
                            editor.putString("password", password);
                            editor.apply();


                            if (email.equals("maorm11@gmail.com") && password.equals("123456")) {

                                Intent intent = new Intent(Login.this, AdminActivity.class);
                                startActivity(intent);
                            } else {  // מעבר למסך הבית
                                Intent intent = new Intent(Login.this, UserPage.class);
                                startActivity(intent);
                            }

                        } else {
                            // התחברות נכשלה (סיסמה לא נכונה או משתמש לא קיים)
                            Toast.makeText(Login.this, "שגיאה בהתחברות: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}