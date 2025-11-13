package com.example.demo.dtos;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentRequestDto {
    
    private String type;
    private int eventId;
    private String name;
    private String eventname;
    private String location;
    private String description;
    private int guests;
    private double price;
    private int foodPricePerPlate;
    private double venueprice;
    private String paymentType;
    private double serviceprice;
    private String eventDate;
    private LocalTime eventtime;

    private List<String> additionalServices = new ArrayList<>();

    // ✅ Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEventname() { return eventname; }
    public void setEventname(String eventname) { this.eventname = eventname; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getFoodPricePerPlate() { return foodPricePerPlate; }
    public void setFoodPricePerPlate(int foodPricePerPlate) { this.foodPricePerPlate = foodPricePerPlate; }

    public double getVenueprice() { return venueprice; }
    public void setVenueprice(double venueprice) { this.venueprice = venueprice; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public double getServiceprice() { return serviceprice; }
    public void setServiceprice(double serviceprice) { this.serviceprice = serviceprice; }

    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }

    public LocalTime getEventtime() { return eventtime; }
    public void setEventtime(LocalTime eventtime) { this.eventtime = eventtime; }

    public List<String> getAdditionalServices() { return additionalServices; }
    public void setAdditionalServices(List<String> additionalServices) { this.additionalServices = additionalServices; }
}
