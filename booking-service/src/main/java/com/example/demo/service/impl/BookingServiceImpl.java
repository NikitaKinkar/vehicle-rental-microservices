package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.BookingDao;
import com.example.demo.model.Booking;
import com.example.demo.service.BookingService;

@Service
public class BookingServiceImpl implements BookingService {

	private final BookingDao bookingDao;
	
	public BookingServiceImpl(BookingDao bookingDao) {
		super();
		this.bookingDao = bookingDao;
	}

	@Override
	public Booking createBooking(Booking booking) {
		Booking book = bookingDao.save(booking);
		if(book==null)
		{
			throw new RuntimeException("Booking not created");
		}
		return book;
	}

	@Override
	public Booking getBookingById(int id) {
		
		return bookingDao.findById(id).orElse(null);
	}

	@Override
	public Booking updateBooking(Booking booking) {
		if(bookingDao.existsById(booking.getId()))
		{
			return bookingDao.save(booking);
		}
		return null;
	}

	@Override
	public int deleteBooking(int id) {
		if(bookingDao.existsById(id))
		{
			bookingDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<Booking> getAllBooking() {
		
		return bookingDao.findAll();
	}

}
