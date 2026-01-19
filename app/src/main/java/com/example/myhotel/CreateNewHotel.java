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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myhotel.model.Hotel;
import com.example.myhotel.utils.ImageUtil;

public class CreateNewHotel extends AppCompatActivity {

    private EditText etname, etArea, etDetails, etWeb, etLat, etLang;

    double lat,lang;
    private Spinner spType ;
    private Button btnGallery, btnCamera, btnAddhotel;
    private ImageView ivIPic;
    private com.example.testapp.services.DatabaseService databaseService;
    private ActivityResultLauncher<Intent> captureImageLauncher;
    /// Activity result launcher for capturing image from camera


    // constant to compare
    // the activity result code
    int SELECT_PICTURE = 200;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_new_hotel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        InitViews();

        /// request permission for the camera and storage
        ImageUtil.requestPermission(this);

        /// get the instance of the database service
        databaseService = com.example.testapp.services.DatabaseService.getInstance();


        /// register the activity result launcher for capturing image from camera
        captureImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        ivIPic.setImageBitmap(bitmap);
                    }
                });


        btnGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageFromGallery();


            }
        });

        btnCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                captureImageFromCamera();

            }
        });

        btnAddhotel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String hotelName = etname.getText().toString();
                String hotelDetails = etDetails.getText().toString();
                String hotelPrice = etIPrice.getText().toString();
                String hotelType = spIType.getSelectedhotel().toString();
                String hotelSize = etISize.getText().toString();


                String imagePic = ImageUtil.convertTo64Base(ivIPic);


                if (hotelName.isEmpty() || hotelDetails.isEmpty() ||
                        hotelPrice.isEmpty() || hotelType.isEmpty() || hotelSize.isEmpty()) {
                    Toast.makeText(CreateNewHotel.this, "אנא מלא את כל השדות", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(CreateNewHotel.this, "המוצר נוסף בהצלחה!", Toast.LENGTH_SHORT).show();
                }
                double price = Double.parseDouble(hotelPrice);
                /// generate a new id for the hotel
                String id = databaseService.generateHotelId();


                Hotel newhotel = new Hotel(id, hotelName, hotelType, hotelSize, price, hotelDetails, imagePic);
                
              //     public Hotel(String id, String name, String area, String type, String pic, String details, String webinfo, double rate, double lat, double lng) {



                    /// save the hotel to the database and get the result in the callback
                databaseService.createNewHotel(newhotel, new com.example.testapp.services.DatabaseService.DatabaseCallback<Void>() {
                    @Override
                    public void onCompleted(Void object) {
                        Log.d("TAG", "hotel added successfully");
                        Toast.makeText(CreateNewHotel.this, "hotel added successfully", Toast.LENGTH_SHORT).show();
                        /// clear the input fields after adding the hotel for the next hotel
                        Log.d("TAG", "Clearing input fields");

                  //      Intent intent = new Intent(CreateNewHotel.this, AdminActivity.class);
                        //    startActivity(intent);


                    }

                    @Override
                    public void onFailed(Exception e) {
                        Log.e("TAG", "Failed to add hotel", e);
                        Toast.makeText(CreateNewHotel.this, "Failed to add food", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void InitViews() {
        etname = findViewById(R.id.etHotelName);
        etArea = findViewById(R.id.etHotelArea);
        spType = findViewById(R.id.spArea);
        etDetails = findViewById(R.id.etHotelDetails);
        etLang = findViewById(R.id.etLang);
        etLat=findViewById(R.id.etLat);
        btnGallery = findViewById(R.id.btnGalleryD);
        btnCamera = findViewById(R.id.btnTakePicD);
        btnAddhotel = findViewById(R.id.btnSaveHotel);
        ivIPic = findViewById(R.id.ivD);
    }


    /// select image from gallery
    private void selectImageFromGallery() {

        imageChooser();
    }

    /// capture image from camera
    private void captureImageFromCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        captureImageLauncher.launch(takePictureIntent);
    }


    void imageChooser() {

        // create an instance of the
        // intent of the type image
        Intent i = new Intent();
        i.setType("image/*");
        i.setAction(Intent.ACTION_GET_CONTENT);

        // pass the constant to compare it
        // with the returned requestCode
        startActivityForResult(Intent.createChooser(i, "Select Picture"), SELECT_PICTURE);
    }

    // this function is triggered when user
    // selects the image from the imageChooser
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {

            // compare the resultCode with the
            // SELECT_PICTURE constant
            if (requestCode == SELECT_PICTURE) {
                // Get the url of the image from data
                Uri selectedImageUri = data.getData();
                if (null != selectedImageUri) {
                    // update the preview image in the layout
                    ivIPic.setImageURI(selectedImageUri);
                }
            }
        }
    }


    }
