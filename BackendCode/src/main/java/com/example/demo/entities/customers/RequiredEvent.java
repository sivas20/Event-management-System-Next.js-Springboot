package com.example.demo.entities.customers;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="requiredevents")
public class RequiredEvent {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column
	private int id;
	@Column
	private String name;
	@Column
	private String eventname;
	@Column
	private double venueprice;
	@Column
	private String location;
	@Column
	private Number guests;
	@Column
	private int foodprice;
	@Column
	private String services;
	@Column
	private double serviceprice;
	@Column
	private double budget;
	@Column
	private String status= "pending";
	@ManyToOne
	@JoinColumn(name = "user_id")
	@JsonIgnoreProperties("requiredevent") 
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
	public double getBudget() {
		return budget;
	}
	public void setBudget(double budget) {
		this.budget = budget;
	}
	public User getUser() {
		return user;
	}
	public void setUser(User user) {
		this.user = user;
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
