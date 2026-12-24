package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Driver;

public interface DriverService {

	public Driver addDriver(Driver driver);
	public Driver getDriverById(int id);
	public Driver updateDriver(Driver driver);
	public int deleteDriver(int id);
	public List<Driver> getAllDriver();
}
