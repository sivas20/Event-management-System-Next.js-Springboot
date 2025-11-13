package com.example.demo.dtos;

import com.example.demo.entities.customers.User;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

public class RequiredEventDto {
	private int id;
	 private String name;
	    private String eventname;
	    private double venueprice;
	    private String location;
	    private Number guests;
	    private int foodprice;
	    private String services;
	    private double serviceprice;
	    private double budget;
	    private String status = "pending";

	    @ManyToOne
	    @JoinColumn(name = "user_id")
	    @JsonBackReference
	    private User user;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getEventname() {
		return eventname;
	}
	public void setEventname(String eventname) {
		this.eventname = eventname;
	}
	public double getVenueprice() {
		return venueprice;
	}
	public void setVenueprice(double venueprice) {
		this.venueprice = venueprice;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public Number getGuests() {
		return guests;
	}
	public void setGuests(Number number) {
		this.guests = number;
	}
	public int getFoodprice() {
		return foodprice;
	}
	public void setFoodprice(int foodprice) {
		this.foodprice = foodprice;
	}
	public String getServices() {
		return services;
	}
	public void setServices(String services) {
		this.services = services;
	}
	public double getServiceprice() {
		return serviceprice;
	}
	public void setServiceprice(double serviceprice) {
		this.serviceprice = serviceprice;
	}
	public double getBudget() {
		return budget;
	}
	public void setBudget(double budget) {
		this.budget = budget;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	

}
