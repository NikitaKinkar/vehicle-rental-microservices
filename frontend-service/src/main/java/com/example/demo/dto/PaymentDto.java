package com.example.demo.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public class PaymentDto {
	private int id;
	private int customerId;
	private int bookingId;
	private int amount;
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate paymentDate;
	private String status;

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public int getCustomerId() { return customerId; }
	public void setCustomerId(int customerId) { this.customerId = customerId; }
	public int getBookingId() { return bookingId; }
	public void setBookingId(int bookingId) { this.bookingId = bookingId; }
	public int getAmount() { return amount; }
	public void setAmount(int amount) { this.amount = amount; }
	public LocalDate getPaymentDate() { return paymentDate; }
	public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
}
