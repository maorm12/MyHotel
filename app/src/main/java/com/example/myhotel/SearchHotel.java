package com.example.myhotel;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myhotel.model.Hotel;
import com.example.myhotel.adapters.HotelAdapter; // וודא שהנתיב נכון
import com.example.myhotel.services.DatabaseService;

import java.util.ArrayList;
import java.util.List;

public class SearchHotel extends AppCompatActivity {

    Spinner spArea;
    Button btnSearch, btnShowAll;
    RecyclerView rvHotels;

    ArrayList<Hotel> allHotels = new ArrayList<>();
    ArrayList<Hotel> filteredHotels = new ArrayList<>();
    HotelAdapter adapter;

    // משתמשים בשירות במקום ברפרנס ישיר
    DatabaseService databaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hotel);


        initViews();


        // אתחול השירות
        databaseService = DatabaseService.getInstance();

        // הגדרת ה-RecyclerView
        rvHotels.setLayoutManager(new LinearLayoutManager(this));
        rvHotels.setHasFixedSize(true);

        // אתחול האדפטר עם הנתונים שהגיעו



        adapter = new HotelAdapter(allHotels, new HotelAdapter.OnHotelClickListener() {
            @Override
            public void onHotelClick(Hotel hotel) {
                // Handle hotel click
                // Log.d(TAG, "Hotel clicked: " + hotel);
                Intent intent = new Intent(SearchHotel.this, HotelProfile.class);
                intent.putExtra("data", hotel);
                startActivity(intent);


            }

            @Override
            public void onLongHotelClick(Hotel hotel) {
                adapter.getHotelList().remove(hotel);
                adapter.notifyDataSetChanged();
            }
        });
        rvHotels.setAdapter(adapter);

        // טעינת הנתונים
        loadHotels();

        // הגדרת הספינר
        // String[] areas = {"הכל", "אילת", "תל אביב", "ירושלים", "צפון", "ים המלח"};
        //ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, areas);
        // spArea.setAdapter(spAdapter);
        spArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String selectedArea = (String) adapterView.getItemAtPosition(i);
                filterHotels(selectedArea);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                adapter.setHotelList(allHotels);
                adapter.notifyDataSetChanged();

            }
        });




        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectedArea = spArea.getSelectedItem().toString();
                filterHotels(selectedArea);

            }
        });

        btnShowAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // מציג את כל הרשימה המקורית
                adapter.setHotelList(allHotels);
                adapter.notifyDataSetChanged();

            }
        });
    }

    private void initViews() {

        spArea = findViewById(R.id.spArea);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);
        rvHotels = findViewById(R.id.rvHotels);

    }

    // הוספתי את onResume כדי שהרשימה תתעדכן כשחוזרים ממסך הוספה
    @Override
    protected void onResume() {
        super.onResume();
        loadHotels();
    }

    private void loadHotels() {
        // שימוש בפונקציה המוכנה שלך מה-DatabaseService
        databaseService.getHotelList(new DatabaseService.DatabaseCallback<List<Hotel>>() {
            @Override
            public void onCompleted(List<Hotel> hotels) {
                allHotels.clear();
                allHotels.addAll(hotels);
                adapter.setHotelList(allHotels);
                adapter.notifyDataSetChanged();


            }

            @Override
            public void onFailed(Exception e) {
                Toast.makeText(SearchHotel.this, " שגיאה בטעינת נתונים"+e.toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterHotels(String area) {


        if (area.contains("הכל")) {
            adapter.setHotelList(allHotels);
            adapter.notifyDataSetChanged();

        } else {
            filteredHotels.clear();
            for (Hotel hotel2 : allHotels) {

                // בדיקה שהאזור לא ריק ושהוא תואם לבחירה
                if (hotel2.getArea() != null && hotel2.getArea().contains(area)) {

                    filteredHotels.add(hotel2);
                }
            }
            adapter.setHotelList(filteredHotels);
        }
        adapter.notifyDataSetChanged();



        if (filteredHotels.isEmpty() && !area.equals("הכל")) {
            Toast.makeText(this, "לא נמצאו מלונות באזור " + area, Toast.LENGTH_SHORT).show();

        }

    }
}