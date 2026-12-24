package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.FeedBack;

public interface FeedBackDao extends JpaRepository<FeedBack, Integer> {

}
