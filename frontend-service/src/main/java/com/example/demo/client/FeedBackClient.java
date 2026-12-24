package com.example.demo.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.FeedBackDto;

@FeignClient(name = "feedback-service")
public interface FeedBackClient {
	@GetMapping("/feedback")
	List<FeedBackDto> getAll();

	@GetMapping("/feedback/{id}")
	FeedBackDto getById(@PathVariable("id") int id);

	@PostMapping("/feedback")
	FeedBackDto create(@RequestBody FeedBackDto feedback);

	@PutMapping("/feedback/{id}")
	FeedBackDto update(@PathVariable("id") int id, @RequestBody FeedBackDto feedback);

	@DeleteMapping("/feedback/{id}")
	void delete(@PathVariable("id") int id);
}
