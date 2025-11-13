package com.example.demo.dtos;

public class EventsDto {
	 private int id;
	 private String eventname;
     private String location;
     private int capacity;
     private double price;
     private String mobile;
     private String image; 
     private String description;
     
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
	 public String getLocation() {
		 return location;
	 }
	 public void setLocation(String location) {
		 this.location = location;
	 }
	 public int getCapacity() {
		 return capacity;
	 }
	 public void setCapacity(int capacity) {
		 this.capacity = capacity;
	 }
	 public double getPrice() {
		 return price;
	 }
	 public void setPrice(double price) {
		 this.price = price;
	 }
	 public String getMobile() {
		 return mobile;
	 }
	 public void setMobile(String mobile) {
		 this.mobile = mobile;
	 }
	 public String getImage() {
		 return image;
	 }
	 public void setImage(String image) {
		 this.image = image;
	 }
	 public String getDescription() {
		 return description;
	 }
	 public void setDescription(String description) {
		 this.description = description;
	 }

}
