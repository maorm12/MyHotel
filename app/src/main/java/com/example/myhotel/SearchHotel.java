package com.example.myhotel;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myhotel.model.Hotel;
import com.example.myhotel.model.HotelAdapter; // וודא שהנתיב נכון
import com.example.myhotel.services.DatabaseService; // השירות שלך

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
    DatabaseService dbService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hotel);

        spArea = findViewById(R.id.spArea);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);
        rvHotels = findViewById(R.id.rvHotels);

        // הגדרת ה-RecyclerView
        rvHotels.setLayoutManager(new LinearLayoutManager(this));
        rvHotels.setHasFixedSize(true);

        adapter = new HotelAdapter(SearchHotel.this, allHotels);
        rvHotels.setAdapter(adapter);

        // הגדרת הספינר
        String[] areas = {"הכל", "אילת", "תל אביב", "ירושלים", "צפון", "ים המלח"};
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, areas);
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spArea.setAdapter(spAdapter);

        // אתחול השירות
        dbService = DatabaseService.getInstance();

        // טעינת הנתונים
        loadHotels();

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filterHotels();
            }
        });

        btnShowAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // מציג את כל הרשימה המקורית
                adapter = new HotelAdapter(SearchHotel.this, allHotels);
                rvHotels.setAdapter(adapter);
            }
        });
    }

    // הוספתי את onResume כדי שהרשימה תתעדכן כשחוזרים ממסך הוספה
    @Override
    protected void onResume() {
        super.onResume();
        loadHotels();
    }

    private void loadHotels() {
        // שימוש בפונקציה המוכנה שלך מה-DatabaseService
        dbService.getHotelList(new DatabaseService.DatabaseCallback<List<Hotel>>() {
            @Override
            public void onCompleted(List<Hotel> hotels) {
                allHotels.clear();
                allHotels.addAll(hotels);

                // אתחול האדפטר עם הנתונים שהגיעו
                adapter.notifyDataSetChanged();

            }

            @Override
            public void onFailed(Exception e) {
                Toast.makeText(SearchHotel.this, "שגיאה בטעינת נתונים", Toast.LENGTH_SHORT).show();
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
                // בדיקה שהאזור לא ריק ושהוא תואם לבחירה
                if (h.getArea() != null && h.getArea().trim().equals(selectedArea)) {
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