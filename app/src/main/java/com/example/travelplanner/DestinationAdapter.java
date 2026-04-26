package com.example.travelplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.Holder> {

    public interface Listener {
        void onToggleFavorite(Destination d);
        void onPlan(Destination d);
        void onDetails(Destination d);
        void onDelete(Destination d);
    }

    private List<Destination> list;
    private Listener listener;

    public DestinationAdapter(List<Destination> list, Listener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_destination, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Destination d = list.get(position);
        holder.txtName.setText(d.getName());
        holder.txtCountry.setText(d.getCountry());

        if (d.hasPlannedTrip()) {
            holder.txtTripInfo.setText("Trip: " + d.getTripStartDate() + " to " + d.getTripEndDate());
        } else {
            holder.txtTripInfo.setText("No trip planned");
        }

        holder.imgFavorite.setImageResource(d.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

        holder.imgFavorite.setOnClickListener(v -> {
            if (listener != null) listener.onToggleFavorite(d);
        });

        holder.btnPlan.setOnClickListener(v -> {
            if (listener != null) listener.onPlan(d);
        });

        holder.btnDetails.setOnClickListener(v -> {
            if (listener != null) listener.onDetails(d);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(d);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateList(List<Destination> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView txtName, txtCountry, txtTripInfo;
        ImageView imgFavorite;
        Button btnPlan, btnDetails, btnDelete;

        Holder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtCountry = itemView.findViewById(R.id.txtCountry);
            txtTripInfo = itemView.findViewById(R.id.txtTripInfo);
            imgFavorite = itemView.findViewById(R.id.imgFavorite);
            btnPlan = itemView.findViewById(R.id.btnPlan);
            btnDetails = itemView.findViewById(R.id.btnDetails);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
