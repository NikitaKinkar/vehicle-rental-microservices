package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.VehicleDao;
import com.example.demo.model.Vehicle;
import com.example.demo.service.VehicleService;

@Service
public class VehicleServiceImpl implements VehicleService {

	private final VehicleDao vehicleDao;
	
	public VehicleServiceImpl(VehicleDao vehicleDao) {
		super();
		this.vehicleDao = vehicleDao;
	}

	@Override
	public Vehicle addVehicle(Vehicle vehicle) {
		
		return vehicleDao.save(vehicle);
	}

	@Override
	public Vehicle getVehicleById(int id) {
		
		return vehicleDao.findById(id).orElse(null);
	}

	@Override
	public Vehicle updateVehicle(Vehicle vehicle) {
		if(vehicleDao.existsById(vehicle.getId()))
		{
			return vehicleDao.save(vehicle);
		}
		return null;
	}

	@Override
	public int deleteVehicle(int id) {
		if(vehicleDao.existsById(id)) {
			vehicleDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<Vehicle> getAllVehicle() {
		
		return vehicleDao.findAll();
	}

}
