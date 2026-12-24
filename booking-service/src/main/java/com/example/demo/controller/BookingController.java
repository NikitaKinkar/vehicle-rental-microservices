package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.client.CustomerClient;
import com.example.demo.client.VehicleClient;
import com.example.demo.dto.CustomerDto;
import com.example.demo.dto.VehicleDto;
import com.example.demo.model.Booking;
import com.example.demo.service.BookingService;

@RestController
@RequestMapping("/booking")
public class BookingController {

	private final BookingService bookingService;
	private final VehicleClient vehicleClient;
	private final CustomerClient customerClient;

	public BookingController(BookingService bookingService,
			VehicleClient vehicleClient,CustomerClient customerClient) {
		super();
		this.bookingService = bookingService;
		this.vehicleClient = vehicleClient;
		this.customerClient = customerClient;
	}
	
	@PostMapping
	public ResponseEntity<Booking> createBooking
	(@RequestBody Booking booking)
	{	
		VehicleDto vehDto =  vehicleClient.getVehicleById(booking.getVehicleId());
	if(vehDto==null) {
		
			return ResponseEntity.notFound().build();
		}
		 CustomerDto cusDto = customerClient.getCustomerById(booking.getCustomerId());
		if(cusDto==null)
		{
			return ResponseEntity.notFound().build();
		}
		booking.setBookingDate(LocalDate.now());
		
	
		Booking book1 = bookingService.createBooking(booking);
		return ResponseEntity.ok(book1);
	}
	
	@GetMapping
	public ResponseEntity<List<Booking>> getAllBooking()
	{
		List<Booking> book = bookingService.getAllBooking();
		return ResponseEntity.ok(book);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Booking> getBookingById(@PathVariable("id") int id)
	{
		Booking book = bookingService.getBookingById(id);
		if(book==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(book);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Booking> updateBooking(@PathVariable("id") int id,
			@RequestBody Booking booking)
	{
		VehicleDto vehDto =  vehicleClient.getVehicleById(booking.getVehicleId());
		if(vehDto==null) {
			
				return ResponseEntity.notFound().build();
			}
			 CustomerDto cusDto = customerClient.getCustomerById(booking.getCustomerId());
			if(cusDto==null)
			{
				return ResponseEntity.notFound().build();
			}
		booking.setId(id);
		booking.setBookingDate(LocalDate.now());
		Booking book= bookingService.updateBooking(booking);
		if(book==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(book);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Booking> deleteBooking(@PathVariable("id") int id)
	{
		int status= bookingService.deleteBooking(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
