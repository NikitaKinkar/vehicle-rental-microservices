package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Driver;
import com.example.demo.service.DriverService;

@RestController
@RequestMapping("/driver")
public class DriverController {

	private final DriverService driverService;

	public DriverController(DriverService driverService) {
		super();
		this.driverService = driverService;
	}
	
	@PostMapping
	public ResponseEntity<Driver> addDriver(@RequestBody Driver driver)
	{
		Driver dri = driverService.addDriver(driver);
		return new ResponseEntity<>(dri,HttpStatus.CREATED);
	}
	
	@GetMapping
	public ResponseEntity<List<Driver>> getAllDriver()
	{
		List<Driver> dir = driverService.getAllDriver();
		return ResponseEntity.ok(dir);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Driver> getDriverById(@PathVariable("id") int id)
	{
		Driver dir = driverService.getDriverById(id);
		if(dir==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dir);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Driver> updateDriver(@PathVariable("id") int id,@RequestBody Driver driver)
{
	driver.setId(id);
	Driver dri = driverService.updateDriver(driver);
	if(dri==null)
	{
		return ResponseEntity.notFound().build();
	}
	return ResponseEntity.ok(dri);
	
}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Driver> deleteDriver(@PathVariable("id") int id)
	{
		int status= driverService.deleteDriver(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
