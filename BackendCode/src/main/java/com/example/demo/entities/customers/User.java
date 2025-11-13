package com.example.demo.entities.customers;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="user")
public class User {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column
	private int id;
	@Column
	private String name;
	@Column
	private String mobile;
	@Column
	private String password;
	@Column
	private String role="Customer";
	@Column
	private String address;

	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
	private UpdateUser updateuser;
	
	@OneToMany(mappedBy="user", cascade = CascadeType.ALL)
	private List<BookingEvent> booking;
	
	@OneToMany(mappedBy="user", cascade = CascadeType.ALL)
	private List<RequiredEvent> requiredevent;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public UpdateUser getUpdateuser() {
		return updateuser;
	}

	public void setUpdateuser(UpdateUser updateuser) {
		this.updateuser = updateuser;
	}

	public List<BookingEvent> getBooking() {
		return booking;
	}

	public void setBooking(List<BookingEvent> booking) {
		this.booking = booking;
	}
	
	
}
