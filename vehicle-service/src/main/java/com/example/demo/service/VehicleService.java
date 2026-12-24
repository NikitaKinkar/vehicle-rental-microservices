package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Vehicle;

public interface VehicleService {

	public Vehicle addVehicle(Vehicle vehicle);
	public Vehicle getVehicleById(int id);
	public Vehicle updateVehicle(Vehicle vehicle);
	public int deleteVehicle(int id);
	public List<Vehicle> getAllVehicle();
}
