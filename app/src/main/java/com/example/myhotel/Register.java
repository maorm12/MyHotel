package com.example.myhotel;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myhotel.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Register extends AppCompatActivity {

    // משתנים לרכיבי המסך
    EditText etFname, etLname, etPhone, etEmail, etPass;
    Button btnReg;

    // משתנים לפיירבייס
    FirebaseAuth mAuth;
    DatabaseReference myRef;

    public static final String MyPREFERENCES = "MyPrefs";

    SharedPreferences sharedpreferences;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 1. אתחול פיירבייס
        mAuth = FirebaseAuth.getInstance();
        // שים לב: כאן אנחנו אומרים לו לשמור בתיקייה שנקראת Users
        myRef = FirebaseDatabase.getInstance().getReference("Users");
        sharedpreferences = getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);


        // 2. חיבור המשתנים לרכיבים בעיצוב
        etFname = findViewById(R.id.etFname);
        etLname = findViewById(R.id.etLname);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPassword);
        btnReg = findViewById(R.id.btnReg);

        // 3. מה קורה כשלוחצים על הכפתור
        btnReg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // המרת הטקסט למחרוזות
                String fname = etFname.getText().toString();
                String lname = etLname.getText().toString();
                String phone = etPhone.getText().toString();
                String email = etEmail.getText().toString();
                String pass = etPass.getText().toString();

                // בדיקות תקינות (ולידציה)
                if (fname.length() < 2 || lname.length() < 2) {
                    Toast.makeText(Register.this, "שם קצר מדי", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pass.length() < 6) {
                    Toast.makeText(Register.this, "סיסמה חייבת להיות לפחות 6 תווים", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!email.contains("@")) {
                    Toast.makeText(Register.this, "אימייל לא תקין", Toast.LENGTH_SHORT).show();
                    return;
                }

                // יצירת משתמש בפיירבייס AUTH
                mAuth.createUserWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // הצלחה! עכשיו נשמור את הפרטים במסד הנתונים
                                FirebaseUser fireUser = mAuth.getCurrentUser();
                                User newUser = new User(fireUser.getUid(), fname, lname, phone, email, pass);
                                SharedPreferences.Editor editor = sharedpreferences.edit();
                                editor.putString("email", email);
                                editor.putString("password", pass);
                                editor.apply();


                                // שמירה בדאטה-בייס תחת ה-ID של המשתמש
                                myRef.child(fireUser.getUid()).setValue(newUser);

                                Toast.makeText(Register.this, "נרשמת בהצלחה!", Toast.LENGTH_LONG).show();

                                // חזרה למסך הראשי
                                Intent intent = new Intent(Register.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                // כישלון
                                Toast.makeText(Register.this, "שגיאה: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });
    }
}