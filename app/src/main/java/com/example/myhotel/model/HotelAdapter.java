package com.example.myhotel.model;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // הוספנו את זה
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myhotel.HotelProfile;
import com.example.myhotel.R;
import java.util.List;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    private Context context;
    private List<Hotel> hotelList;

    public HotelAdapter(Context context, List<Hotel> hotelList) {
        this.context = context;
        this.hotelList = hotelList;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.one_hotel, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        Hotel hotel = hotelList.get(position);

        holder.tvName.setText(hotel.getName());
        holder.tvArea.setText(hotel.getArea());
        holder.tvType.setText(hotel.getType());

        // --- קוד עם "מרגל" (DEBUG) ---
        String picName = hotel.getPic();

        if (picName != null && !picName.isEmpty()) {
            picName = picName.trim(); // מנקה רווחים

            // אנחנו מחפשים תמונה בשם picName בתיקיית drawable
            int resId = context.getResources().getIdentifier(picName, "drawable", context.getPackageName());

            if (resId != 0) {
                // הצלחה! מציגים תמונה
                holder.ivPic.setImageResource(resId);
            } else {
                // כישלון! מציגים גלריה
                holder.ivPic.setImageResource(android.R.drawable.ic_menu_gallery);

                // ה"מרגל" - הודעה שתגיד לנו מה השתבש
                // זה יקפוץ רק אם הוא לא מוצא את התמונה
                Toast.makeText(context, "לא מוצא את הקובץ: " + picName, Toast.LENGTH_LONG).show();
            }
        } else {
            holder.ivPic.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, HotelProfile.class);
                intent.putExtra("data", hotel);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hotelList.size();
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvArea, tvType;
        ImageView ivPic;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvHotelName);
            tvArea = itemView.findViewById(R.id.tvHotelArea);
            tvType = itemView.findViewById(R.id.tvHotelType);
            ivPic = itemView.findViewById(R.id.ivHotelPic);
        }
    }
}