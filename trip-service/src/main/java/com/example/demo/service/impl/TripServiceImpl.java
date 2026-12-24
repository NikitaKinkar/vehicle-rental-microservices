package com.example.demo.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.TripDao;
import com.example.demo.model.Trip;
import com.example.demo.service.TripService;

@Service
public class TripServiceImpl implements TripService {

	private final TripDao tripDao;
	
	public TripServiceImpl(TripDao tripDao) {
		super();
		this.tripDao = tripDao;
	}

	@Override
	public Trip createTrip(Trip trip) {
		Trip trip1 = tripDao.save(trip);
		if(trip1==null) {
			throw new RuntimeException("trip not created");
		}
		return trip1;
	}

	@Override
	public Trip getTripById(int id) {
		
		return tripDao.findById(id).orElse(null);
	}

	@Override
	public Trip updateTrip(Trip trip) {
		if(tripDao.existsById(trip.getId()))
		{
			return tripDao.save(trip);
		}
		return null;
	}

	@Override
	public int deleteTrip(int id) {
		if(tripDao.existsById(id))
		{
			tripDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<Trip> getAllTrip() {
		
		return tripDao.findAll();
	}

}
