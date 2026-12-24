package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.VehicleDto;

@FeignClient(name = "vehicle-service")
public interface VehicleClient {
	@GetMapping("/vehicle")
	List<VehicleDto> getAll();

	@GetMapping("/vehicle/{id}")
	VehicleDto getById(@PathVariable("id") int id);

	@PostMapping("/vehicle")
	VehicleDto create(@RequestBody VehicleDto vehicle);

	@PutMapping("/vehicle/{id}")
	VehicleDto update(@PathVariable("id") int id, @RequestBody VehicleDto vehicle);

	@DeleteMapping("/vehicle/{id}")
	void delete(@PathVariable("id") int id);
}
