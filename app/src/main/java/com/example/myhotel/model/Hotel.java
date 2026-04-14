package com.example.myhotel.model;

import java.io.Serializable;

public class Hotel implements Serializable {
    private String id;
    private String name;
    private String area;
    private String type;
    private String pic;
    private String details;
    private String webinfo;
    private double rate;
    protected  double sumRate;
    protected  int numberOfReviews;

    // --- תוספת בשביל מפה ---
    private double lat; // קו רוחב
    private double lng; // קו אורך
    // ----------------------

    public Hotel() {
    }

    public Hotel(String id, String name, String area, String type, String pic, String details, String webinfo, double rate, double sumRate, int numberOfReviews, double lat, double lng) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.type = type;
        this.pic = pic;
        this.details = details;
        this.webinfo = webinfo;
        this.rate = rate;
        this.sumRate = sumRate;
        this.numberOfReviews = numberOfReviews;
        this.lat = lat;
        this.lng = lng;
    }

    public Hotel(String id, String name, String area, String type, String pic, String details, String webinfo,  double lat, double lng) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.type = type;
        this.pic = pic;
        this.details = details;
        this.webinfo = webinfo;
        this.rate = 0.0;
        this.sumRate = 0.0;
        this.numberOfReviews = 0;
        this.lat = lat;
        this.lng = lng;
    }

    // Getters and Setters רגילים...
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getWebinfo() { return webinfo; }
    public void setWebinfo(String webinfo) { this.webinfo = webinfo; }

    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }

    // --- Getters and Setters למפה ---
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }

    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public double getSumRate() {
        return sumRate;
    }

    public void setSumRate(double sumRate) {
        this.sumRate = sumRate;
    }

    public int getNumberOfReviews() {
        return numberOfReviews;
    }

    public void setNumberOfReviews(int numberOfReviews) {
        this.numberOfReviews = numberOfReviews;
    }
}