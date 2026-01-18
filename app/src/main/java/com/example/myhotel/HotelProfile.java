package com.example.myhotel;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myhotel.model.Hotel;

public class HotelProfile extends AppCompatActivity {

    TextView tvName, tvArea, tvType, tvDetails;
    ImageView ivProfilePic;
    Button btnOrder, btnMap;
    Hotel currentHotel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_profile);

        // 1. חיבור לרכיבים
        tvName = findViewById(R.id.tvProfileName);
        tvArea = findViewById(R.id.tvProfileArea);
        tvType = findViewById(R.id.tvProfileType);
        tvDetails = findViewById(R.id.tvProfileDetails);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnOrder = findViewById(R.id.btnOrder);
        btnMap = findViewById(R.id.btnMap);

        // 2. קבלת הנתונים
        if (getIntent().getExtras() != null) {
            currentHotel = (Hotel) getIntent().getSerializableExtra("data");

            if (currentHotel != null) {
                tvName.setText(currentHotel.getName());
                tvArea.setText("אזור: " + currentHotel.getArea());
                tvType.setText("סוג: " + currentHotel.getType());
                tvDetails.setText(currentHotel.getDetails());

                // --- התיקון: שימוש בקבצים מקומיים במקום Glide ---
                String picName = currentHotel.getPic();
                if (picName != null && !picName.isEmpty()) {
                    // מנקים רווחים
                    picName = picName.trim();

                    // מחפשים את התמונה בתיקיית ה-drawable
                    int resId = getResources().getIdentifier(picName, "drawable", getPackageName());

                    if (resId != 0) {
                        // מציגים את התמונה שנמצאה
                        ivProfilePic.setImageResource(resId);
                    } else {
                        // לא נמצא - מציגים ברירת מחדל
                        ivProfilePic.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
            }
        }

        // 3. כפתור מפה
        btnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentHotel != null) {
                    String geoUri = "geo:" + currentHotel.getLat() + "," + currentHotel.getLng() + "?q=" + currentHotel.getLat() + "," + currentHotel.getLng() + "(" + currentHotel.getName() + ")";
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
                    startActivity(intent);
                }
            }
        });

        // 4. כפתור הזמנה
        btnOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentHotel != null && currentHotel.getWebinfo() != null) {
                    String url = currentHotel.getWebinfo();
                    if (!url.startsWith("http")) url = "https://" + url;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                }
            }
        });
    }
}