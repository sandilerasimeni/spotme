package com.example.spotme;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RideRequestsAdapter extends RecyclerView.Adapter<RideRequestsAdapter.RequestViewHolder> {

    public interface OnRequestActionListener {
        void onAcceptClicked(Ride ride);
        void onHeadingClicked(Ride ride);
        void onArrivedClicked(Ride ride);
        void onCompleteClicked(Ride ride);
    }

    private List<Ride> requestList;
    private OnRequestActionListener callback;

    public RideRequestsAdapter(List<Ride> requestList, OnRequestActionListener callback) {
        this.requestList = requestList;
        this.callback = callback;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ride_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Ride ride = requestList.get(position);

        holder.tvPassengerName.setText("Passenger: " + ride.getPassengerName());
        holder.tvPickupAddress.setText("Pickup: " + ride.getPickupAddress());
        holder.tvRequestTime.setText("Time: " + ride.getRequestedAt());
        // Show buttons based on ride status
        holder.btnAccept.setVisibility(ride.getStatus().equals("REQUESTED") ? View.VISIBLE : View.GONE);
        holder.btnHeading.setVisibility(ride.getStatus().equals("ACCEPTED") ? View.VISIBLE : View.GONE);
        holder.btnArrived.setVisibility(ride.getStatus().equals("HEADING") ? View.VISIBLE : View.GONE);
        holder.btnComplete.setVisibility(ride.getStatus().equals("ARRIVED") ? View.VISIBLE : View.GONE);

        holder.btnAccept.setOnClickListener(v -> callback.onAcceptClicked(ride));
        holder.btnHeading.setOnClickListener(v -> callback.onHeadingClicked(ride));
        holder.btnArrived.setOnClickListener(v -> callback.onArrivedClicked(ride));
        holder.btnComplete.setOnClickListener(v -> callback.onCompleteClicked(ride));
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        public TextView tvPassengerName, tvPickupAddress, tvRequestTime;
        public Button btnAccept, btnHeading, btnArrived, btnComplete;

        public RequestViewHolder(View itemView) {
            super(itemView);
            tvPassengerName = itemView.findViewById(R.id.tvPassengerName);
            tvPickupAddress = itemView.findViewById(R.id.tvPickupAddress);
            tvRequestTime = itemView.findViewById(R.id.tvRequestTime);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnHeading = itemView.findViewById(R.id.btnHeading);
            btnArrived = itemView.findViewById(R.id.btnArrived);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}
