package com.example.myhotel;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myhotel.model.Hotel;
import com.example.myhotel.utils.ImageUtil;
import com.example.myhotel.services.DatabaseService;

public class CreateNewHotel extends AppCompatActivity {

    private EditText etname, etDetails, etLat, etLang, etWebInfo;
    private Spinner spType, spArea;
    private Button btnGallery, btnCamera, btnAddhotel;
    private ImageView ivIPic;

    double lat = 0.0, lang = 0.0;

    private DatabaseService databaseService;
    private ActivityResultLauncher<Intent> captureImageLauncher;
    int SELECT_PICTURE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_new_hotel);

        InitViews();
        ImageUtil.requestPermission(this);
        databaseService = DatabaseService.getInstance();

        captureImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        ivIPic.setImageBitmap(bitmap);
                    }
                });

        btnGallery.setOnClickListener(v -> imageChooser());

        btnCamera.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            captureImageLauncher.launch(takePictureIntent);
        });

        btnAddhotel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String hotelName = etname.getText().toString();
                String hotelDetails = etDetails.getText().toString();
                String hotellatStr = etLat.getText().toString();
                String hotelLangStr = etLang.getText().toString();
                String webInfo = etWebInfo.getText().toString();
                String hotelArea = spArea.getSelectedItem() != null ? spArea.getSelectedItem().toString() : "";
                String hotelType = spType.getSelectedItem() != null ? spType.getSelectedItem().toString() : "";
                String imagePic = ImageUtil.convertTo64Base(ivIPic);

                // כאן הסרתי את הבדיקה של hotelWeb
                if (hotelName.isEmpty() || hotelDetails.isEmpty() ||
                        hotelArea.isEmpty() || hotellatStr.isEmpty() || hotelLangStr.isEmpty()) {
                    Toast.makeText(CreateNewHotel.this, "אנא מלא את כל השדות", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    lat = Double.parseDouble(hotellatStr);
                    lang = Double.parseDouble(hotelLangStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(CreateNewHotel.this, "המיקום חייב להיות מספר תקין", Toast.LENGTH_SHORT).show();
                    return;
                }

                String id = databaseService.generateHotelId();
                // שלחתי מחרוזת ריקה "" במקום ה-Web
                Hotel newhotel = new Hotel(id, hotelName, hotelArea, hotelType, imagePic, hotelDetails, webInfo, lat, lang);

                databaseService.createNewHotel(newhotel, new DatabaseService.DatabaseCallback<Void>() {
                    @Override
                    public void onCompleted(Void object) {
                        Toast.makeText(CreateNewHotel.this, "המלון נוסף בהצלחה!", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onFailed(Exception e) {
                        Toast.makeText(CreateNewHotel.this, "שגיאה בשמירת הנתונים", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void InitViews() {
        etname = findViewById(R.id.etHotelName);
        spArea = findViewById(R.id.spHotelArea);
        spType = findViewById(R.id.spHotelType);
        etDetails = findViewById(R.id.etHotelDetails);
        etLang = findViewById(R.id.etLang);
        etLat = findViewById(R.id.etLat);
        btnGallery = findViewById(R.id.btnGalleryD);
        btnCamera = findViewById(R.id.btnTakePicD);
        btnAddhotel = findViewById(R.id.btnSaveHotel);
        ivIPic = findViewById(R.id.ivD);
        etWebInfo=findViewById(R.id.etHotelWeb);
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
                ivIPic.setImageURI(selectedImageUri);
            }
        }
    }
}