package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.DriverDto;

@FeignClient(name = "driver-service")
public interface DriverClient {
	@GetMapping("/driver")
	List<DriverDto> getAll();

	@GetMapping("/driver/{id}")
	DriverDto getById(@PathVariable("id") int id);

	@PostMapping("/driver")
	DriverDto create(@RequestBody DriverDto driver);

	@PutMapping("/driver/{id}")
	DriverDto update(@PathVariable("id") int id, @RequestBody DriverDto driver);

	@DeleteMapping("/driver/{id}")
	void delete(@PathVariable("id") int id);
}
