package com.example.societymanagementadminpanel;

public class Society {
    private String society_name;
    private String society_head;
    private String security_head_name;
    private String city;

    public Society() {
        // Default constructor required for Firestore
    }

    public Society(String society_name, String society_head, String security_head_name, String city) {
        this.society_name = society_name;
        this.society_head = society_head;
        this.security_head_name = security_head_name;
        this.city = city;
    }

    public String getsociety_name() {
        return society_name;
    }

    public void setsociety_name(String society_name) {
        this.society_name = society_name;
    }

    public String getsociety_head() {
        return society_head;
    }

    public void setsociety_head(String society_head) {
        this.society_head = society_head;
    }

    public String getsecurity_head_name() {
        return security_head_name;
    }

    public void setsecurity_head_name(String security_head_name) {
        this.security_head_name = security_head_name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}

