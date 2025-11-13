package com.example.demo.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entities.admin.Events;

public interface EventsRepo extends JpaRepository<Events, Integer> {
	

}
