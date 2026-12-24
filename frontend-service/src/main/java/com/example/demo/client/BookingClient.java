package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.BookingDto;

@FeignClient(name = "booking-service")
public interface BookingClient {
	@GetMapping("/booking")
	List<BookingDto> getAll();

	@GetMapping("/booking/{id}")
	BookingDto getById(@PathVariable("id") int id);

	@PostMapping("/booking")
	BookingDto create(@RequestBody BookingDto booking);

	@PutMapping("/booking/{id}")
	BookingDto update(@PathVariable("id") int id, @RequestBody BookingDto booking);

	@DeleteMapping("/booking/{id}")
	void delete(@PathVariable("id") int id);
}
