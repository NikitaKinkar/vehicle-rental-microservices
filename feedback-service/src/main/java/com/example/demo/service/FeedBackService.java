package com.example.demo.service;

import java.util.List;

import com.example.demo.model.FeedBack;

public interface FeedBackService {

	public FeedBack createFeedBack(FeedBack feedBack);
	public FeedBack getFeedBackById(int id);
	public FeedBack updateFeedBack(FeedBack feedBack);
	public int deleteFeedBack(int id);
	public List<FeedBack> getAllFeedBack();
}
