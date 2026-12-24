package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Booking;

public interface BookingService {

	public Booking createBooking(Booking booking);
	public Booking getBookingById(int id);
	public Booking updateBooking(Booking booking);
	public int deleteBooking(int id);
	public List<Booking> getAllBooking();
}
