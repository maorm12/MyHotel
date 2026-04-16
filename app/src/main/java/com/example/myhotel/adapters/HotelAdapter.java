package com.example.myhotel.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast; // הוספנו את זה
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myhotel.HotelProfile;
import com.example.myhotel.R;
import com.example.myhotel.model.Hotel;
import com.example.myhotel.model.Hotel;
import com.example.myhotel.utils.ImageUtil;

import java.util.List;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    public interface OnHotelClickListener {
        void onHotelClick(Hotel hotel);
        void onLongHotelClick(Hotel hotel);
    }

    private List<Hotel> hotelList;
    private final HotelAdapter.OnHotelClickListener onHotelClickListener;

    public HotelAdapter(List<Hotel> hotelList, OnHotelClickListener onHotelClickListener) {
        this.hotelList = hotelList;
        this.onHotelClickListener = onHotelClickListener;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.one_hotel, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        Hotel hotel = hotelList.get(position);

        holder.tvName.setText(hotel.getName());
        holder.tvArea.setText(hotel.getArea());
        holder.tvType.setText(hotel.getType());
        holder.ratingBar.setRating((float) hotel.getRate());

        // --- קוד עם "מרגל" (DEBUG) ---
        String picName = hotel.getPic();

        if (picName != null && !picName.isEmpty()) {
            picName = picName.trim(); // מנקה רווחים


            holder.ivPic.setImageBitmap(ImageUtil.convertFrom64base(picName));
        }
        else{
                // ה"מרגל" - הודעה שתגיד לנו מה השתבש
                // זה יקפוץ רק אם הוא לא מוצא את התמונה
              //  Toast.makeText(parent.getContext(), "לא מוצא את הקובץ: " + picName, Toast.LENGTH_LONG).show();


            holder.ivPic.setImageResource(android.R.drawable.ic_menu_gallery);
        }



        holder.itemView.setOnClickListener(v -> {
            if (onHotelClickListener != null) {
                onHotelClickListener.onHotelClick(hotel);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (onHotelClickListener != null) {
                onHotelClickListener.onLongHotelClick(hotel);
            }
            return true;
        });
        


    }

    public List<Hotel> getHotelList() {
        return hotelList;
    }



    public void setHotelList(  List<Hotel> hotelList) {
        this.hotelList = hotelList;
    }


    

    @Override
    public int getItemCount() {
        return hotelList.size();
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvArea, tvType;

        RatingBar ratingBar;
        ImageView ivPic;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvHotelName);
            tvArea = itemView.findViewById(R.id.tvHotelArea);
            tvType = itemView.findViewById(R.id.tvHotelType);
            ivPic = itemView.findViewById(R.id.ivHotelPic);
            ratingBar=itemView.findViewById(R.id.rbHotelRate);
        }
    }
}