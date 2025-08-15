package com.example.societymanagementadminpanel;

public class Visitor {
    private String visitor_id;
    private String society_name;
    private String visitor_name;
    private String visitor_mobile_no;
    private String block_no_to_visit;
    private String flat_no_to_visit;
    private String visit_date_and_time;
    private String visitor_status;

    // Default constructor required for Firestore
    public Visitor() {
    }

    // Constructor to initialize visitor name and visit date
    public Visitor(String visitor_id, String society_name, String visitor_name, String visitor_mobile_no, String block_no_to_visit, String flat_no_to_visit, String visit_date_and_time, String visitor_status) {
        this.visitor_id = visitor_id;
        this.society_name = society_name;
        this.visitor_name = visitor_name;
        this.visitor_mobile_no = visitor_mobile_no;
        this.block_no_to_visit = block_no_to_visit;
        this.flat_no_to_visit = flat_no_to_visit;
        this.visit_date_and_time = visit_date_and_time;
        this.visitor_status = visitor_status;
    }
    // Getters and setters for all fields
    public String getVisitor_id() {
        return visitor_id;
    }

    public void setVisitor_id(String visitor_id) {
        this.visitor_id = visitor_id;
    }
    public String getSociety_name() {
        return society_name;
    }

    public void setSociety_name(String society_name) {
        this.society_name = society_name;
    }

    public String getVisitor_name() {
        return visitor_name;
    }

    public void setVisitor_name(String visitor_name) {
        this.visitor_name = visitor_name;
    }

    public String getVisitor_mobile_no() {
        return visitor_mobile_no;
    }

    public void setVisitor_mobile_no(String visitor_mobile_no) {
        this.visitor_mobile_no = visitor_mobile_no;
    }

    public String getBlock_no_to_visit() {
        return block_no_to_visit;
    }

    public void setBlock_no_to_visit(String block_no_to_visit) {
        this.block_no_to_visit = block_no_to_visit;
    }

    public String getFlat_no_to_visit() {
        return flat_no_to_visit;
    }

    public void setFlat_no_to_visit(String flat_no_to_visit) {
        this.flat_no_to_visit = flat_no_to_visit;
    }

    public String getVisit_date_and_time() {
        return visit_date_and_time;
    }

    public void setVisit_date_and_time(String visit_date_and_time) {
        this.visit_date_and_time = visit_date_and_time;
    }

    public String getVisitor_status() {
        return visitor_status;
    }

    public void setVisitor_status(String visitor_status) {
        this.visitor_status = visitor_status;
    }
}
