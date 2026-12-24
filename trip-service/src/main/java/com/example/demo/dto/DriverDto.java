package com.example.demo.dto;

public class DriverDto {

	private int id;
	private String name;
	private String email;
	private int licensenumber;
	private String specialization;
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
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public int getLicensenumber() {
		return licensenumber;
	}
	public void setLicensenumber(int licensenumber) {
		this.licensenumber = licensenumber;
	}
	public String getSpecialization() {
		return specialization;
	}
	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}
	
}
