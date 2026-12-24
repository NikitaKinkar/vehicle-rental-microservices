package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.CustomerDto;

@FeignClient(name = "customer-service")
public interface CustomerClient {
	@GetMapping("/customer")
	List<CustomerDto> getAll();

	@GetMapping("/customer/{id}")
	CustomerDto getById(@PathVariable("id") int id);

	@PostMapping("/customer")
	CustomerDto create(@RequestBody CustomerDto customer);

	@PutMapping("/customer/{id}")
	CustomerDto update(@PathVariable("id") int id, @RequestBody CustomerDto customer);

	@DeleteMapping("/customer/{id}")
	void delete(@PathVariable("id") int id);
}
