package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Customer;

public interface CustomerService {

	public Customer addCustomer(Customer customer);
	public Customer getCustomerById(int id);
	public Customer updateCustomer(Customer customer);
	public List<Customer> getAllCustomer();
	public int deleteCustomer(int id);
}
