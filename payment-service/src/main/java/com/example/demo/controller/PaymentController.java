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
import com.example.demo.dto.BookingDto;
import com.example.demo.dto.CustomerDto;
import com.example.demo.model.Payment;
import com.example.demo.service.PaymentService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

	private final PaymentService paymentService;
	private final BookingClient bookingClient;
	private final CustomerClient customerClient;

	public PaymentController(PaymentService paymentService,CustomerClient customerClient,
			BookingClient bookingClient) {
		super();
		this.paymentService = paymentService;
		this.bookingClient = bookingClient;
		this.customerClient = customerClient;
	}
	
	@PostMapping
	public ResponseEntity<Payment> createPayment(@RequestBody Payment pay)
	{
	 BookingDto	bookDto =	bookingClient.getBookingById(pay.getBookingId());
		if(bookDto==null)
		{
			return ResponseEntity.notFound().build();
		}
		CustomerDto customer =	customerClient.getCustomerById(pay.getCustomerId());
		if(customer==null)
		{
			return ResponseEntity.notFound().build();
		}
		
		pay.setPaymentDate(LocalDate.now());
		
		Payment payment = paymentService.createPayment(pay);
		return new ResponseEntity<>(payment,HttpStatus.CREATED);
	}
	
	@GetMapping
	public ResponseEntity<List<Payment>> getAllBooking()
	{
		List<Payment> pay = paymentService.getAllPayment();
		return ResponseEntity.ok(pay);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Payment> getBookingById(@PathVariable("id") int id)
	{
		Payment pay = paymentService.getPaymentById(id);
		if(pay==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(pay);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Payment> updateBooking(@PathVariable("id") int id,
			@RequestBody Payment pay)
	{
		BookingDto	bookDto =	bookingClient.getBookingById(pay.getBookingId());
		if(bookDto==null)
		{
			return ResponseEntity.notFound().build();
		}
		CustomerDto customer =	customerClient.getCustomerById(pay.getCustomerId());
		if(customer==null)
		{
			return ResponseEntity.notFound().build();
		}
			pay.setId(id);
			pay.setPaymentDate(LocalDate.now());
		Payment payment= paymentService.updatePayment(pay);
		if(payment==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(payment);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Payment> deletePayment(@PathVariable("id") int id)
	{
		int status= paymentService.deletePayment(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
}
