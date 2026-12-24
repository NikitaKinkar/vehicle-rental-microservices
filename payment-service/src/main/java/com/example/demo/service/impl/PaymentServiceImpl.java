package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.PaymentDao;
import com.example.demo.model.Payment;
import com.example.demo.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

	private final PaymentDao paymentDao;
	
	public PaymentServiceImpl(PaymentDao paymentDao) {
		super();
		this.paymentDao = paymentDao;
	}

	@Override
	public Payment createPayment(Payment payment) {
		Payment pay = paymentDao.save(payment);
		if(pay==null) {
			throw new RuntimeException("payment not created");
		}
		return pay;
	}

	@Override
	public Payment getPaymentById(int id) {
		
		return paymentDao.findById(id).orElse(null);
	}

	@Override
	public Payment updatePayment(Payment payment) {
		if(paymentDao.existsById(payment.getId()))
		{
			return paymentDao.save(payment);
		}
		return null;
	}

	@Override
	public int deletePayment(int id) {
		if(paymentDao.existsById(id))
		{
			paymentDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<Payment> getAllPayment() {
		
		return paymentDao.findAll();
	}

}
