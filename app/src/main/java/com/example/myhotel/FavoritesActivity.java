package com.example.myhotel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myhotel.adapters.HotelAdapter;
import com.example.myhotel.model.Hotel;
import com.example.myhotel.services.DatabaseService;
import java.util.ArrayList;
import java.util.List;

// הוספנו implements כדי שה-Activity יוכל לשמש כ-Listener ללחיצות
public class FavoritesActivity extends AppCompatActivity implements HotelAdapter.OnHotelClickListener {

    RecyclerView rvFavorites;
    HotelAdapter adapter;
    List<Hotel> favoriteHotels;
    DatabaseService databaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // אתחול רכיבים
        rvFavorites = findViewById(R.id.rvFavorites);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));

        favoriteHotels = new ArrayList<>();
        databaseService = DatabaseService.getInstance();

        loadFavorites();
    }

    private void loadFavorites() {
        // קריאה לשירות כדי לקבל את המלונות המועדפים
        databaseService.getFavoriteHotels(new DatabaseService.DatabaseCallback<List<Hotel>>() {
            @Override
            public void onCompleted(List<Hotel> hotels) {
                favoriteHotels = hotels;

                // יצירת האדפטר - עכשיו FavoritesActivity.this מתקבל כתקין כי הוספנו implements
                adapter = new HotelAdapter(favoriteHotels, FavoritesActivity.this);
                rvFavorites.setAdapter(adapter);

                if (favoriteHotels.isEmpty()) {
                    Toast.makeText(FavoritesActivity.this, "אין מלונות שמורים", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailed(Exception e) {
                Toast.makeText(FavoritesActivity.this, "שגיאה בטעינת המועדפים", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * פונקציה זו מופעלת כאשר לוחצים על מלון ברשימה
     * היא נדרשת בגלל ה-implements HotelAdapter.OnHotelClickListener
     */
    @Override
    public void onHotelClick(Hotel hotel) {
        // מעבר לדף הפרופיל של המלון שנבחר
        Intent intent = new Intent(FavoritesActivity.this, HotelProfile.class);
        intent.putExtra("data", hotel);
        startActivity(intent);
    }

    @Override
    public void onLongHotelClick(Hotel hotel) {

    }
}