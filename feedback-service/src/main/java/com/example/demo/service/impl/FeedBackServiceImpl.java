package com.example.demo.service.impl;

import java.util.List;


import org.springframework.stereotype.Service;

import com.example.demo.dao.FeedBackDao;
import com.example.demo.model.FeedBack;
import com.example.demo.service.FeedBackService;

@Service
public class FeedBackServiceImpl implements FeedBackService {

	private final FeedBackDao feedBackDao;
	
	public FeedBackServiceImpl(FeedBackDao feedBackDao) {
		super();
		this.feedBackDao = feedBackDao;
	}

	@Override
	public FeedBack createFeedBack(FeedBack feedBack) {
		FeedBack feedBack1 = feedBackDao.save(feedBack);
		if(feedBack1==null) {
			throw new RuntimeException("trip not created");
		}
		return feedBack1;
	}

	@Override
	public FeedBack getFeedBackById(int id) {
		
		return feedBackDao.findById(id).orElse(null);
	}

	@Override
	public FeedBack updateFeedBack(FeedBack feedBack) {
		if(feedBackDao.existsById(feedBack.getId()))
		{
			return feedBackDao.save(feedBack);
		}
		return null;
	}

	@Override
	public int deleteFeedBack(int id) {
		if(feedBackDao.existsById(id))
		{
			feedBackDao.deleteById(id);
			return 1;
		}
		return 0;
	}

	@Override
	public List<FeedBack> getAllFeedBack() {
		return feedBackDao.findAll();
	}

}
