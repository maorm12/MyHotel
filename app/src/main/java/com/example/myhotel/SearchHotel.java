package com.example.myhotel;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView; // שים לב לייבוא החדש

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.myhotel.model.Hotel;
import com.example.myhotel.model.HotelAdapter;

import java.util.ArrayList;

public class SearchHotel extends AppCompatActivity {

    Spinner spArea;
    Button btnSearch, btnShowAll;
    RecyclerView rvHotels; // שינינו מ-ListView ל-RecyclerView

    ArrayList<Hotel> allHotels = new ArrayList<>();
    ArrayList<Hotel> filteredHotels = new ArrayList<>();
    HotelAdapter adapter;

    DatabaseReference mRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hotel);

        spArea = findViewById(R.id.spArea);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);
        rvHotels = findViewById(R.id.rvHotels);

        // --- הגדרת ה-RecyclerView (חובה!) ---
        rvHotels.setLayoutManager(new LinearLayoutManager(this));
        rvHotels.setHasFixedSize(true);
        // -------------------------------------

        String[] areas = {"הכל", "אילת", "תל אביב", "ירושלים", "צפון", "ים המלח"};
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, areas);
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spArea.setAdapter(spAdapter);

        mRef = FirebaseDatabase.getInstance().getReference("Hotels");
        loadHotelsFromFirebase();

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filterHotels();
            }
        });

        btnShowAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adapter = new HotelAdapter(SearchHotel.this, allHotels);
                rvHotels.setAdapter(adapter);
            }
        });
    }

    private void loadHotelsFromFirebase() {
        mRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allHotels.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Hotel hotel = data.getValue(Hotel.class);
                    if (hotel != null) {
                        allHotels.add(hotel);
                    }
                }
                // יצירת המתאם החדש
                adapter = new HotelAdapter(SearchHotel.this, allHotels);
                rvHotels.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SearchHotel.this, "שגיאה בטעינה", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterHotels() {
        String selectedArea = spArea.getSelectedItem().toString();

        if (selectedArea.equals("הכל")) {
            adapter = new HotelAdapter(SearchHotel.this, allHotels);
        } else {
            filteredHotels.clear();
            for (Hotel h : allHotels) {
                if (h.getArea() != null && h.getArea().equals(selectedArea)) {
                    filteredHotels.add(h);
                }
            }
            adapter = new HotelAdapter(SearchHotel.this, filteredHotels);
        }

        rvHotels.setAdapter(adapter);

        if (filteredHotels.isEmpty() && !selectedArea.equals("הכל")) {
            Toast.makeText(this, "לא נמצאו מלונות באזור " + selectedArea, Toast.LENGTH_SHORT).show();
        }
    }
}