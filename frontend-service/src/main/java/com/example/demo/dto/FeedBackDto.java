package com.example.demo.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public class FeedBackDto {
	private int id;
	private int customerId;
	private int tripId;
	private int bookingId;
	private int ratingScores;
	private String comments;
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate feedbackDate;

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public int getCustomerId() { return customerId; }
	public void setCustomerId(int customerId) { this.customerId = customerId; }
	public int getTripId() { return tripId; }
	public void setTripId(int tripId) { this.tripId = tripId; }
	public int getBookingId() { return bookingId; }
	public void setBookingId(int bookingId) { this.bookingId = bookingId; }
	public int getRatingScores() { return ratingScores; }
	public void setRatingScores(int ratingScores) { this.ratingScores = ratingScores; }
	public String getComments() { return comments; }
	public void setComments(String comments) { this.comments = comments; }
	public LocalDate getFeedbackDate() { return feedbackDate; }
	public void setFeedbackDate(LocalDate feedbackDate) { this.feedbackDate = feedbackDate; }
}
