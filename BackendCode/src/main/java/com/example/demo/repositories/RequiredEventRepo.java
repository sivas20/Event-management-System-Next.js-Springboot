package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entities.customers.RequiredEvent;
import com.example.demo.entities.customers.User;

public interface RequiredEventRepo extends JpaRepository<RequiredEvent, Integer> {

	Optional<RequiredEvent> findById(int id);
	
	 List<RequiredEvent> findByUser(User user);

}
