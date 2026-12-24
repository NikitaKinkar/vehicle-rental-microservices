package com.example.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.dto.BookingDto;

@FeignClient(name="booking-service")
public interface BookingClient {

	@GetMapping("/booking/{id}")
	public BookingDto getBookingById(@PathVariable("id") int id);
	
}
