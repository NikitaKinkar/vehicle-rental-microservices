package com.example.demo.controller;

import java.time.LocalDate;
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

import com.example.demo.client.DriverClient;
import com.example.demo.client.VehicleClient;
import com.example.demo.dto.DriverDto;
import com.example.demo.dto.VehicleDto;
import com.example.demo.model.Trip;
import com.example.demo.service.TripService;

@RestController
@RequestMapping("/trip")
public class TripController {

	private final TripService tripService;
	private final DriverClient driverClient;
	private final VehicleClient vehicleClient;
	
	public TripController(TripService tripService, DriverClient driverClient, VehicleClient vehicleClient) {
		super();
		this.tripService = tripService;
		this.driverClient = driverClient;
		this.vehicleClient = vehicleClient;
	}
	
	@PostMapping
	public ResponseEntity<Trip> createTrip(@RequestBody Trip trip)
	{
			DriverDto drive=driverClient.findDriverById(trip.getDriverId());
		if(drive==null)
		{
			return ResponseEntity.notFound().build();
		}
		VehicleDto vehDto=	vehicleClient.findVehicleById(trip.getVehicleId());
		if(vehDto==null)
		{
			return ResponseEntity.notFound().build();
		}
		
		trip.setDueDate(LocalDate.now());
		
		Trip trip1 = tripService.createTrip(trip);
		return new ResponseEntity<>(trip1,HttpStatus.CREATED);
	}
	
	@GetMapping
	public ResponseEntity<List<Trip>> getAllTrip()
	{
		List<Trip> trip = tripService.getAllTrip();
		return ResponseEntity.ok(trip);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Trip> getTripById(@PathVariable("id") int id)
	{
		Trip trip = tripService.getTripById(id);
		if(trip==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(trip);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Trip> updateTrip(@PathVariable("id") int id,
			@RequestBody Trip trip)
	{

		DriverDto drive=driverClient.findDriverById(trip.getDriverId());
	if(drive==null)
	{
		return ResponseEntity.notFound().build();
	}
	VehicleDto vehDto=	vehicleClient.findVehicleById(trip.getVehicleId());
	if(vehDto==null)
	{
		return ResponseEntity.notFound().build();
	}
	
		trip.setId(id);
		trip.setDueDate(LocalDate.now());
		Trip trip1= tripService.updateTrip(trip);
		if(trip1==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(trip1);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Trip> deleteTrip(@PathVariable("id") int id)
	{
		int status= tripService.deleteTrip(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
