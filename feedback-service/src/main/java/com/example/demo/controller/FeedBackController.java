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

import com.example.demo.client.BookingClient;
import com.example.demo.client.CustomerClient;
import com.example.demo.client.TripClient;
import com.example.demo.dto.BookingDto;
import com.example.demo.dto.CustomerDto;
import com.example.demo.dto.TripDto;
import com.example.demo.model.FeedBack;
import com.example.demo.service.FeedBackService;

@RestController
@RequestMapping("/feedback")
public class FeedBackController {

	private final FeedBackService feedBackService;
	private final CustomerClient customerClient;
	private final BookingClient bookingClient;
	private final TripClient tripClient;
	
	public FeedBackController(FeedBackService feedBackService, CustomerClient customerClient,
			BookingClient bookingClient, TripClient tripClient) {
		super();
		this.feedBackService = feedBackService;
		this.customerClient = customerClient;
		this.bookingClient = bookingClient;
		this.tripClient = tripClient;
	}
	
	@PostMapping
	public ResponseEntity<FeedBack> createFeedBack(@RequestBody FeedBack feedback)
	{
		CustomerDto customer =	customerClient.getCustomerById(feedback.getCustomerId());
		if(customer==null)
		{
			return ResponseEntity.notFound().build();
		}
		
		
		BookingDto book =	bookingClient.getBookingById(feedback.getBookingId());
		if(book==null){
			return ResponseEntity.notFound().build();
		}
		
		TripDto trip =	tripClient.getTripById(feedback.getTripId());
		if(trip==null) {
			return ResponseEntity.notFound().build();
		}
		
		feedback.setFeedbackDate(LocalDate.now());
		
		FeedBack feed = feedBackService.createFeedBack(feedback);
		return new ResponseEntity<>(feed,HttpStatus.CREATED);
	}
	
	@GetMapping
	public ResponseEntity<List<FeedBack>> getAllFeedBack()
	{
		List<FeedBack> feedBack = feedBackService.getAllFeedBack();
		return ResponseEntity.ok(feedBack);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<FeedBack> getFeedBackById(@PathVariable("id") int id)
	{
		FeedBack feedBack = feedBackService.getFeedBackById(id);
		if(feedBack==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(feedBack);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<?> updateFeedBack(@PathVariable("id") int id,
			@RequestBody FeedBack feedback)
	{
		CustomerDto customer =	customerClient.getCustomerById(feedback.getCustomerId());
	if(customer==null)
	{
		return ResponseEntity.notFound().build();
	}
	
	
	BookingDto book =	bookingClient.getBookingById(feedback.getBookingId());
	if(book==null){
		return ResponseEntity.notFound().build();
	}
	
	TripDto trip =	tripClient.getTripById(feedback.getTripId());
	if(trip==null) {
		return ResponseEntity.notFound().build();
	}
	
		
		feedback.setId(id);
		feedback.setFeedbackDate(LocalDate.now());
		FeedBack feedBack1= feedBackService.updateFeedBack(feedback);
		if(feedBack1==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(feedBack1);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<FeedBack> deleteFeedBack(@PathVariable("id") int id)
	{
		int status= feedBackService.deleteFeedBack(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
