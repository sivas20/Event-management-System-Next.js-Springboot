package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entities.admin.Admin;

public interface AdminRepo extends JpaRepository<Admin, Integer> {

	Optional<Admin> findByName(String name);

	boolean existsByMobile(String mobile);

}
