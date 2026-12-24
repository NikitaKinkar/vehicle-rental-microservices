package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Payment;

public interface PaymentService {

	public Payment createPayment(Payment payment);
	public Payment getPaymentById(int id);
	public Payment updatePayment(Payment payment);
	public int deletePayment(int id);
	public List<Payment> getAllPayment();
}
