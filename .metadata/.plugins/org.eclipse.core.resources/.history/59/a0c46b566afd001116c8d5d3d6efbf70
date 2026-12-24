package com.example.demo.controller;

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

import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;

@RestController
@RequestMapping("/customer")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		super();
		this.customerService = customerService;
	}
	
	@PostMapping
	public ResponseEntity<Customer> addCustomer(@RequestBody Customer customer)
	{
		Customer cus=customerService.addCustomer(customer);
		
      return new ResponseEntity<>(cus,HttpStatus.CREATED);

	}
	@GetMapping
	public ResponseEntity<List<Customer>> getAllCustomer()
	{
		List<Customer> customer=customerService.getAllCustomer();
		return ResponseEntity.ok(customer);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Customer> getCustomerById(@PathVariable("id") int id)
{
		Customer cus= customerService.getCustomerById(id);
		if(cus==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(cus);
}
	
	@PutMapping("/{id}")
	 public ResponseEntity<Customer> updateCustomer(@PathVariable("id") int id,
			 @RequestBody Customer customer)
	 {
		customer.setId(id);
		Customer cus=customerService.updateCustomer(customer);
		if(cus==null)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(cus);
	 }
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Customer> deleteCustomer(@PathVariable("id") int id)
	{
		int status=customerService.deleteCustomer(id);
		if(status==0)
		{
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}
	
}
