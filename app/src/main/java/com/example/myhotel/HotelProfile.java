package com.example.myhotel;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myhotel.model.Hotel;
import com.example.myhotel.services.DatabaseService;
import com.example.myhotel.utils.ImageUtil;

public class HotelProfile extends AppCompatActivity {

    // רכיבי ממשק משתמש
    TextView tvName, tvArea, tvType, tvDetails;
    ImageView ivProfilePic;
    ImageButton btnFavorite; // כפתור הלב
    Button btnOrder, btnMap, btnSubmitRating;
    RatingBar rbHotelRating, rbUserRate;

    // נתונים ושירותים
    Hotel currentHotel;
    DatabaseService databaseService;
    boolean isFavorite = false; // משתנה למעקב אחרי מצב הלב

    // בחירת תמונה
    int SELECT_PICTURE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_profile);

        // אתחול שירות הדאטה-בייס
        databaseService = DatabaseService.getInstance();

        // 1. חיבור לרכיבים מה-XML
        tvName = findViewById(R.id.tvProfileName);
        tvArea = findViewById(R.id.tvProfileArea);
        tvType = findViewById(R.id.tvProfileType);
        tvDetails = findViewById(R.id.tvProfileDetails);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnOrder = findViewById(R.id.btnOrder);
        btnMap = findViewById(R.id.btnMap);
        btnFavorite = findViewById(R.id.btnFavorite); // הלב

        // רכיבי הדירוג
        rbHotelRating = findViewById(R.id.rbHotelRating);
        rbUserRate = findViewById(R.id.rbUserRate);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);

        // 2. קבלת נתוני המלון מה-Intent
        if (getIntent().getExtras() != null) {
            currentHotel = (Hotel) getIntent().getSerializableExtra("data");

            if (currentHotel != null) {
                displayHotelDetails();
                checkIfFavorite(); // בדיקה אם המלון כבר במועדפים בטעינת המסך
            }
        }

        // 3. לוגיקה של לחיצה על הלב (מועדפים)
        btnFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isFavorite = !isFavorite; // החלפת המצב (Toggle)

                databaseService.toggleFavorite(currentHotel.getId(), isFavorite, new DatabaseService.DatabaseCallback<Void>() {
                    @Override
                    public void onCompleted(Void object) {
                        updateFavoriteIcon();
                        String msg = isFavorite ? "נוסף למועדפים" : "הוסר מהמועדפים";
                        Toast.makeText(HotelProfile.this, msg, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailed(Exception e) {
                        isFavorite = !isFavorite; // החזרה למצב קודם במקרה של שגיאה
                        Toast.makeText(HotelProfile.this, "שגיאה בעדכון המועדפים", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // 4. כפתור שליחת דירוג
        btnSubmitRating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float userRating = rbUserRate.getRating();
                if (userRating > 0) {
                    databaseService.addRatingToHotel(currentHotel, userRating, new DatabaseService.DatabaseCallback<Void>() {
                        @Override
                        public void onCompleted(Void object) {
                            Toast.makeText(HotelProfile.this, "תודה על הדירוג!", Toast.LENGTH_SHORT).show();
                            // עדכון ה-UI עם הממוצע החדש שחושב בסרוויס
                            rbHotelRating.setRating((float) currentHotel.getRate());
                            rbUserRate.setRating(0); // איפוס הבחירה של המשתמש
                        }

                        @Override
                        public void onFailed(Exception e) {
                            Toast.makeText(HotelProfile.this, "שגיאה בשליחת הדירוג", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(HotelProfile.this, "אנא בחר מספר כוכבים לדירוג", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 5. כפתור מפה
        btnMap.setOnClickListener(v -> {
            if (currentHotel != null) {
                String geoUri = "geo:" + currentHotel.getLat() + "," + currentHotel.getLng() +
                        "?q=" + currentHotel.getLat() + "," + currentHotel.getLng() +
                        "(" + currentHotel.getName() + ")";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
                startActivity(intent);
            }
        });

        // 6. כפתור הזמנה (קישור לאתר)
        btnOrder.setOnClickListener(v -> {
            if (currentHotel != null && currentHotel.getWebinfo() != null) {
                String url = currentHotel.getWebinfo();
                if (!url.startsWith("http")) url = "https://" + url;
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });

        // 7. לחיצה על התמונה כדי להחליף אותה (גלריה)
        // ivProfilePic.setOnClickListener(v -> imageChooser());
    }

    /**
     * בדיקה מול Firebase האם המלון הזה נמצא במועדפים של המשתמש
     */
    private void checkIfFavorite() {
        databaseService.isHotelFavorite(currentHotel.getId(), new DatabaseService.DatabaseCallback<Boolean>() {
            @Override
            public void onCompleted(Boolean exists) {
                isFavorite = exists;
                updateFavoriteIcon();
            }

            @Override
            public void onFailed(Exception e) {
                // במקרה של שגיאה נשאיר את הלב ריק כברירת מחדל
            }
        });
    }

    /**
     * עדכון האייקון של הלב לפי המשתנה isFavorite
     */
    private void updateFavoriteIcon() {
        if (isFavorite) {
            btnFavorite.setImageResource(R.drawable.ic_fav_full);
        } else {
            btnFavorite.setImageResource(R.drawable.ic_fav_border);
        }
    }

    /**
     * הצגת פרטי המלון במסך
     */
    private void displayHotelDetails() {
        tvName.setText(currentHotel.getName());
        tvArea.setText("אזור: " + currentHotel.getArea());
        tvType.setText("סוג: " + currentHotel.getType());
        tvDetails.setText(currentHotel.getDetails());

        // הצגת הדירוג הממוצע
        rbHotelRating.setRating((float) currentHotel.getRate());

        // טעינת תמונה (Base64)
        if (currentHotel.getPic() != null && !currentHotel.getPic().isEmpty()) {
            try {
                ivProfilePic.setImageBitmap(ImageUtil.convertFrom64base(currentHotel.getPic()));
            } catch (Exception e) {
                ivProfilePic.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }

    /**
     * פתיחת גלריית התמונות של המכשיר
     */
    void imageChooser() {
        Intent i = new Intent();
        i.setType("image/*");
        i.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(i, "בחר תמונה למלון"), SELECT_PICTURE);
    }

    /**
     * תוצאה של בחירת תמונה מהגלריה
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == SELECT_PICTURE && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                ivProfilePic.setImageURI(selectedImageUri);

                // המרת התמונה החדשה ל-Base64 ועדכון בדאטה-בייס
                String imagePic = ImageUtil.convertTo64Base(ivProfilePic);
                currentHotel.setPic(imagePic);

                databaseService.updateHotel(currentHotel, new DatabaseService.DatabaseCallback<Void>() {
                    @Override
                    public void onCompleted(Void object) {
                        Toast.makeText(HotelProfile.this, "התמונה עודכנה בהצלחה", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailed(Exception e) {
                        Toast.makeText(HotelProfile.this, "שגיאה בעדכון התמונה", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }
}