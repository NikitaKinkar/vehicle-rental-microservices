package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Trip;

public interface TripService {

	public Trip createTrip(Trip trip);
	public Trip getTripById(int id);
	public Trip updateTrip(Trip trip);
	public int deleteTrip(int id);
	public List<Trip> getAllTrip();
}
