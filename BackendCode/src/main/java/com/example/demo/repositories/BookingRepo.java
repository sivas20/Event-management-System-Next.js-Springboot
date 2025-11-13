package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entities.customers.BookingEvent;
import com.example.demo.entities.customers.User;

public interface BookingRepo extends JpaRepository<BookingEvent, Long> {


	List<BookingEvent> findByEventidAndEventdate(long id, String eventDate);


	long countByUser(User user);

	List<BookingEvent> findByUserId(int userId);

}
