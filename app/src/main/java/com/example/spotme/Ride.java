package com.example.spotme;

public class Ride {
    private String rideId;
    private String passengerId;
    private String driverId;
    private String pickupAddress;
    private String status;
    private String requestedAt;
    private double fare;
    private String passengerName;
    private double price;
    private String driverName;

    // No-argument constructor (ADD THIS)
    public Ride() {
        // Empty constructor needed for database operations
    }

    // Constructor with parameters
    public Ride(String rideId, String passengerId, String driverId, String pickupAddress,
                String status, String requestedAt, double fare) {
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.driverId = driverId;
        this.pickupAddress = pickupAddress;
        this.status = status;
        this.requestedAt = requestedAt;
        this.fare = fare;
    }

    // Getters and Setters (keep all your existing ones)
    public String getRideId() {
        return rideId;
    }

    public void setRideId(String rideId) {
        this.rideId = rideId;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        this.passengerId = passengerId;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }



    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }



    public void setRequestedAt(String requestedAt) {
        this.requestedAt = requestedAt;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public String getPassengerName() {
        return passengerName;
    }
    private String requestTime;
    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }
    private String pickup;
    public String getDriverName() {
        return driverName;
    }
    public Ride(String rideId, String passengerId, String passengerName, String pickup, String status, String requestTime) {
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.pickup = pickup;
        this.status = status;
        this.requestTime = requestTime;
        this.price = 0.0; // Default value since it wasn't provided
    }
    public String getPickup() {
        return pickup;
    }
    // In Ride.java - Ensure you use these consistently
    public String getPickupAddress() {
        // If pickupAddress is null, try to return 'pickup' (the one from your constructor)
        return pickupAddress != null ? pickupAddress : pickup;
    }

    public String getRequestedAt() {
        // If requestedAt is null, try to return 'requestTime' (the one from your constructor)
        return requestedAt != null ? requestedAt : requestTime;
    }

    public void setPickup(String pickup) {
        this.pickup = pickup;
    }


    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }
}