package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.DriverDao;
import com.example.demo.model.Driver;
import com.example.demo.service.DriverService;

@Service
public class DriverServiceImpl implements DriverService {

	private final DriverDao driverDao;
	
	public DriverServiceImpl(DriverDao driverDao) {
		super();
		this.driverDao = driverDao;
	}

	@Override
	public Driver addDriver(Driver driver) {
		
		return driverDao.save(driver);
	}

	@Override
	public Driver getDriverById(int id) {
		
		return driverDao.findById(id).orElse(null);
	}

	@Override
	public Driver updateDriver(Driver driver) {
		if(driverDao.existsById(driver.getId()))
		{
			return driverDao.save(driver);
		}
		return null;
	}

	@Override
	public int deleteDriver(int id) {
		if(driverDao.existsById(id))
		{
			driverDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<Driver> getAllDriver() {
		return driverDao.findAll();
	}

}
