package com.example.myhotel;

import static androidx.core.app.ActivityCompat.startActivityForResult;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myhotel.model.Hotel;
import com.example.myhotel.services.DatabaseService;
import com.example.myhotel.utils.ImageUtil;

public class HotelProfile extends AppCompatActivity {

    TextView tvName, tvArea, tvType, tvDetails;
    ImageView ivProfilePic;
    Button btnOrder, btnMap;
    Hotel currentHotel;



    private ActivityResultLauncher<Intent> captureImageLauncher;
    int SELECT_PICTURE = 200;


    DatabaseService databaseService;

    Button btnGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_profile);

        databaseService=DatabaseService.getInstance();

        // 1. חיבור לרכיבים
        tvName = findViewById(R.id.tvProfileName);
        tvArea = findViewById(R.id.tvProfileArea);
        tvType = findViewById(R.id.tvProfileType);
        tvDetails = findViewById(R.id.tvProfileDetails);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnOrder = findViewById(R.id.btnOrder);
        btnMap = findViewById(R.id.btnMap);

        btnGallery = findViewById(R.id.btnGoGalerry);






        captureImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        ivProfilePic.setImageBitmap(bitmap);
                    }
                });

        btnGallery.setOnClickListener(v -> imageChooser());


        String imagePic = ImageUtil.convertTo64Base(ivProfilePic);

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
                        ivProfilePic.setImageBitmap( ImageUtil.convertFrom64base(currentHotel.getPic()));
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




void imageChooser() {
    Intent i = new Intent();
    i.setType("image/*");
    i.setAction(Intent.ACTION_GET_CONTENT);
    startActivityForResult(Intent.createChooser(i, "Select Picture"), SELECT_PICTURE);
}

@Override
public void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (resultCode == RESULT_OK && requestCode == SELECT_PICTURE) {
        Uri selectedImageUri = data.getData();
        if (null != selectedImageUri) {
            ivProfilePic.setImageURI(selectedImageUri);
        }
    }

    String imagePic = ImageUtil.convertTo64Base(ivProfilePic);

    currentHotel.setPic(imagePic);

    databaseService.updateHotel(currentHotel, new DatabaseService.DatabaseCallback<Void>() {
        @Override
        public void onCompleted(Void object) {

        }

        @Override
        public void onFailed(Exception e) {

        }
    });
}
}