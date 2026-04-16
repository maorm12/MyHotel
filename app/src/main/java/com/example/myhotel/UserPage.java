package com.example.myhotel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserPage extends AppCompatActivity {

    private TextView tvWelcome;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_page);

        // חיבור לרכיבים
        tvWelcome = findViewById(R.id.tvUserWelcome);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // שליפת השם הפרטי של המשתמש והצגתו
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            mDatabase.child("Users").child(uid).child("firstName").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String name = snapshot.getValue(String.class);
                        tvWelcome.setText("ברוך הבא " + name);
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) {
                    Toast.makeText(UserPage.this, "שגיאה בטעינת נתונים", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // מעבר למסך חיפוש מלונות
    public void searchHotels(View view) {
        Intent intent = new Intent(this, SearchHotel.class);
        startActivity(intent);
    }

    // מעבר למסך המלונות המועדפים (השמורים)
    public void myHotels(View view) {
        // כאן אנחנו מחברים את ה-Activity החדש שיצרת
        Intent intent = new Intent(this, FavoritesActivity.class);
        startActivity(intent);
    }
    public void myUser(View view) {
        Intent intent = new Intent(this, UserProfileActivity.class);
        startActivity(intent);
    }
}