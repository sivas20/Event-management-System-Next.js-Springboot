package com.example.demo.entities.customers;

import java.util.List;

import jakarta.persistence.Column;

public class PaymentRequest {
    private int eventId;
    private String eventname;
    private String mobile;
    private String eventtime; // Changed to String to match frontend format "HH:mm:00"
    private int guests;
    private double price;
    private String location;
    private String description;
    @Column(name = "foodprice", nullable = true)
    private Double foodprice;
    private int foodPricePerPlate; // Added to match frontend
    private Double venueprice;
    private String serviceprice;
    private String eventDate;
    private String paymentType;
    private String type;
    private List<String> additionalServices;

    // getters and setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }

    public Double getFoodprice() { return foodprice; }
    public void setFoodprice(Double foodprice) { this.foodprice = foodprice; }

    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getEventtime() { return eventtime; }
    public void setEventtime(String eventtime) { this.eventtime = eventtime; }
    
    public int getFoodPricePerPlate() { return foodPricePerPlate; }
    public void setFoodPricePerPlate(int foodPricePerPlate) { this.foodPricePerPlate = foodPricePerPlate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getEventname() { return eventname; }
    public void setEventname(String eventname) { this.eventname = eventname; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Double getVenueprice() { return venueprice; }
    public void setVenueprice(Double venueprice) { this.venueprice = venueprice; }

    public String getServiceprice() { return serviceprice; }
    public void setServiceprice(String serviceprice) { this.serviceprice = serviceprice; }

    public List<String> getAdditionalServices() { return additionalServices; }
    public void setAdditionalServices(List<String> additionalServices) { this.additionalServices = additionalServices; }
}
