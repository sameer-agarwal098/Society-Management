package com.example.societymanagementadminpanel;

public class Amenity {
    private String amenityID;
    private String amenityName;
    private String amenityPrice;
    private String amenityState;

    public Amenity() {
        // Default constructor required for Firestore
    }

    public Amenity(String amenityID, String amenityName, String amenityPrice, String amenityState) {
        this.amenityID = amenityID;
        this.amenityName = amenityName;
        this.amenityPrice = amenityPrice;
        this.amenityState = amenityState;
    }

    public String getAmenityID() {
        return amenityID;
    }

    public void setAmenityID(String amenityID) {
        this.amenityID = amenityID;
    }

    public String getAmenityName() {
        return amenityName;
    }

    public void setAmenityName(String amenityName) {
        this.amenityName = amenityName;
    }

    public String getAmenityPrice() {
        return amenityPrice;
    }

    public void setAmenityPrice(String amenityPrice) {
        this.amenityPrice = amenityPrice;
    }

    public String getAmenityState() {
        return amenityState;
    }

    public void setAmenityState(String amenityState) {
        this.amenityState = amenityState;
    }
}
