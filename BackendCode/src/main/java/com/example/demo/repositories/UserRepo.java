package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entities.customers.User;

public interface UserRepo extends JpaRepository<User, Integer> {
	boolean existsByMobile(String mobile);

	Optional<User> findByName(String name);

	Optional<User> findByMobile(String mobile);



}
