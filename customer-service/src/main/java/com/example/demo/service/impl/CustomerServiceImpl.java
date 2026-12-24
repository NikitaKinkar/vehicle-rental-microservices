package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.CustomerDao;
import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;
@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerDao customerDao;

	public CustomerServiceImpl(CustomerDao customerDao) {
		super();
		this.customerDao = customerDao;
	}

	@Override
	public Customer addCustomer(Customer customer) {
		return customerDao.save(customer);
	}

	@Override
	public Customer getCustomerById(int id) {
		
		return customerDao.findById(id).orElse(null);
	}

	@Override
	public Customer updateCustomer(Customer customer) {
		if(customerDao.existsById(customer.getId()))
		{
			return customerDao.save(customer);
		}
		return null;
	}

	@Override
	public List<Customer> getAllCustomer() {
		
		return customerDao.findAll();
	}

	@Override
	public int deleteCustomer(int id) {
		if(customerDao.existsById(id))
		{
			customerDao.deleteById(id);
			return 1;
		}
		return 0;
	}

}
