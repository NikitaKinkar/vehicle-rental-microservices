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

import com.example.demo.model.Vehicle;
import com.example.demo.service.VehicleService;

@RestController
@RequestMapping("/vehicle")
public class VehicleController {

	private final VehicleService vehicleService;

	public VehicleController(VehicleService vehicleService) {
		super();
		this.vehicleService = vehicleService;
	}
	
	@PostMapping
	public ResponseEntity<Vehicle> addVehicle(@RequestBody Vehicle vehicle)
	{
		Vehicle veh = vehicleService.addVehicle(vehicle);
		return new ResponseEntity<>(veh,HttpStatus.CREATED);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Vehicle> getVehicleById(@PathVariable("id") int id)
	{
		Vehicle veh = vehicleService.getVehicleById(id);
		if(veh==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(veh);
	}
	
	@GetMapping
	public ResponseEntity<List<Vehicle>> getAllVehicle()
	{
		List<Vehicle> veh= vehicleService.getAllVehicle();
		return ResponseEntity.ok(veh);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Vehicle> updateVehicle(@PathVariable("id") int id,
			@RequestBody Vehicle vehicle)
	{
		vehicle.setId(id);
		Vehicle veh = vehicleService.updateVehicle(vehicle);
		if(veh==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(veh);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Vehicle> deleteVehicle(@PathVariable("id") int id)
	{
		int status= vehicleService.deleteVehicle(id);
		if(status==0) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
