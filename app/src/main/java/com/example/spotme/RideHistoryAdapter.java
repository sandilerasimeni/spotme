package com.example.spotme;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RideHistoryAdapter extends RecyclerView.Adapter<RideHistoryAdapter.RideHistoryViewHolder> {

    private List<Ride> rideList;

    public RideHistoryAdapter(List<Ride> rideList) {
        this.rideList = rideList;
    }

    @NonNull
    @Override
    public RideHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ride_history, parent, false);
        return new RideHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RideHistoryViewHolder holder, int position) {
        Ride ride = rideList.get(position);

        // Pickup location
        holder.tvRidePickup.setText(ride.getPickupAddress());

        // Status
        holder.tvRideStatus.setText("Status: " + ride.getStatus());
        holder.tvRideStatus.setTextColor(getStatusColor(ride.getStatus()));

        // Driver name
        if (ride.getDriverName() != null && !ride.getDriverName().isEmpty()) {
            holder.tvRideDriverName.setText("Driver: " + ride.getDriverName());
        } else {
            holder.tvRideDriverName.setText("Driver: Not assigned");
        }

        // Fare
        holder.tvRideFare.setText(String.format("Fare: $%.2f", ride.getFare()));

        // ✅ CORRECT: use formatted time directly (DO NOT parse it again)
        holder.tvRideTime.setText("Time: " + ride.getRequestedAt());
    }


    @Override
    public int getItemCount() {
        return rideList.size();
    }

    // Helper method to format timestamp


    // Helper method to get color based on status
    private int getStatusColor(String status) {
        switch (status) {
            case "COMPLETED":
                return 0xFF3DDC84; // Green
            case "CANCELLED":
                return 0xFFF44336; // Red
            case "REQUESTED":
                return 0xFFFF9800; // Orange
            case "ACCEPTED":
                return 0xFF2196F3; // Blue
            case "HEADING":
                return 0xFF9C27B0; // Purple
            case "ARRIVED":
                return 0xFF4CAF50; // Green
            default:
                return 0xFF757575; // Gray
        }
    }

    // Update method for refreshing data
    public void updateRideList(List<Ride> newRideList) {
        rideList.clear();
        rideList.addAll(newRideList);
        notifyDataSetChanged();
    }

    public static class RideHistoryViewHolder extends RecyclerView.ViewHolder {
        public TextView tvRidePickup, tvRideStatus, tvRideDriverName, tvRideFare, tvRideTime;

        public RideHistoryViewHolder(View itemView) {
            super(itemView);
            tvRidePickup = itemView.findViewById(R.id.tvRidePickup);
            tvRideStatus = itemView.findViewById(R.id.tvRideStatus);
            tvRideDriverName = itemView.findViewById(R.id.tvRideDriverName);
            tvRideFare = itemView.findViewById(R.id.tvRideFare);
            tvRideTime = itemView.findViewById(R.id.tvRideTime);
        }
    }
}