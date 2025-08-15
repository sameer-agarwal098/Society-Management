package com.example.societymanagementadminpanel;

public class AdminVisitor {
    private String visitorName;
    private String visitDateAndTime;

    public AdminVisitor() {
        // Empty constructor needed for Firestore
    }

    public AdminVisitor(String visitorName, String visitDateAndTime) {
        this.visitorName = visitorName;
        this.visitDateAndTime = visitDateAndTime;
    }

    public String getVisitorName() {
        return visitorName;
    }

    public void setVisitorName(String visitorName) {
        this.visitorName = visitorName;
    }

    public String getVisitDateAndTime() {
        return visitDateAndTime;
    }

    public void setVisitDateAndTime(String visitDateAndTime) {
        this.visitDateAndTime = visitDateAndTime;
    }
}
