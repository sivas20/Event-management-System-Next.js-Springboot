package com.example.demo.entities.jwtauthontication;

import com.example.demo.repositories.AdminRepo;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AdminService implements UserDetailsService {

    private final AdminRepo adminRepo;

    public AdminService(AdminRepo adminRepo) {
        this.adminRepo = adminRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.example.demo.entities.admin.Admin admin = adminRepo.findByName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Admin not found"));
        return User.builder()
                .username(admin.getName())
                .password(admin.getPassword()) // should be encoded
                .roles("ADMIN")
                .build();
    }
}
