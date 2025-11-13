package com.example.demo.entities.admin;

import jakarta.persistence.*;

@Entity
@Table(name="admin")
public class Admin {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int id;
    private String name;
    private String mobile;
    private String role="Admin";
    private String password;
    private String address;
    @OneToOne(mappedBy="admin", cascade = CascadeType.ALL, orphanRemoval = true)
    private UpdateAdmin updateadmin;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public UpdateAdmin getUpdateadmin() { return updateadmin; }

    public void setUpdateadmin(UpdateAdmin updateadmin) {
        this.updateadmin = updateadmin;
        if (updateadmin != null) {
            updateadmin.setAdmin(this);
        }
    }
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
}
