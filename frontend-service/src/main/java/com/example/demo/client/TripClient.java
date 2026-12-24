package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.TripDto;

@FeignClient(name = "trip-service")
public interface TripClient {
	@GetMapping("/trip")
	List<TripDto> getAll();

	@GetMapping("/trip/{id}")
	TripDto getById(@PathVariable("id") int id);

	@PostMapping("/trip")
	TripDto create(@RequestBody TripDto trip);

	@PutMapping("/trip/{id}")
	TripDto update(@PathVariable("id") int id, @RequestBody TripDto trip);

	@DeleteMapping("/trip/{id}")
	void delete(@PathVariable("id") int id);
}
