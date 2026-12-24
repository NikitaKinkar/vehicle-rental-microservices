package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.PaymentDto;

@FeignClient(name = "payment-service")
public interface PaymentClient {
	@GetMapping("/payment")
	List<PaymentDto> getAll();

	@GetMapping("/payment/{id}")
	PaymentDto getById(@PathVariable("id") int id);

	@PostMapping("/payment")
	PaymentDto create(@RequestBody PaymentDto payment);

	@PutMapping("/payment/{id}")
	PaymentDto update(@PathVariable("id") int id, @RequestBody PaymentDto payment);

	@DeleteMapping("/payment/{id}")
	void delete(@PathVariable("id") int id);
}
