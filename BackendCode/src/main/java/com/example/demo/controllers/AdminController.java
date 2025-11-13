package com.example.demo.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dtos.CustomerDto;
import com.example.demo.dtos.EventsDto;
import com.example.demo.dtos.ProfileDto;
import com.example.demo.dtos.RequiredEventDto;
import com.example.demo.entities.admin.Admin;
import com.example.demo.entities.admin.Events;
import com.example.demo.entities.admin.UpdateAdmin;
import com.example.demo.entities.customers.RequiredEvent;
import com.example.demo.entities.customers.User;
import com.example.demo.entities.jwtauthontication.Token;
import com.example.demo.repositories.AdminRepo;
import com.example.demo.repositories.EventsRepo;
import com.example.demo.repositories.RequiredEventRepo;
import com.example.demo.repositories.UserRepo;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/Admin")
public class AdminController {

    private final EventsRepo eventsRepo;
    private final RequiredEventRepo erepo;
    private final UserRepo repo;
    private final AdminRepo adminRepo;
    private final AuthenticationManager authManager;
    private final Token jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AdminController(EventsRepo eventsRepo,
    		UserRepo repo,
    		RequiredEventRepo erepo,
            AdminRepo adminRepo,
            @Qualifier("authenticationManagerAdmin") AuthenticationManager authManager,
            Token jwtUtil,
            @Qualifier("passwordEncoderAdmin")  PasswordEncoder passwordEncoder) {
this.eventsRepo = eventsRepo;
this.erepo=erepo;
this.repo=repo;
this.adminRepo = adminRepo;
this.authManager = authManager;
this.jwtUtil = jwtUtil;
this.passwordEncoder = passwordEncoder;
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Admin admin) {
        if (adminRepo.existsByMobile(admin.getMobile())) {
            return ResponseEntity.badRequest().body("User already exists with this mobile number!");
        }
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        Admin saveadmin = adminRepo.save(admin);
        return ResponseEntity.ok(Map.of(
                "message", "User registered successfully",
                "id", saveadmin.getId(),
                "name", saveadmin.getName()
        ));
    } 
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginData) {
        Optional<Admin> userOpt = adminRepo.findByName(loginData.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not found!");
        }
        Admin dbUser = userOpt.get();
        if (!passwordEncoder.matches(loginData.getPassword(), dbUser.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid password!");
        }
        String token = jwtUtil.generateToken(dbUser.getName());
        return ResponseEntity.ok(Map.of(
                "role", dbUser.getRole(),
                "name", dbUser.getName(),
                "id", dbUser.getId(),
                "token", token
        ));
    }
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token found");
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        String username = jwtUtil.extractUserName(token);
        Optional<Admin> adminOpt = adminRepo.findByName(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            admin.setPassword(null);
            ProfileDto profile = new ProfileDto();
            profile.setId(admin.getId());
            profile.setName(admin.getName());
            profile.setMobile(admin.getMobile());
            profile.setAddress(admin.getAddress());
            if (admin.getUpdateadmin() != null) {
                UpdateAdmin ua = admin.getUpdateadmin();
                profile.setDob(ua.getDob());
                if (ua.getImage() != null && ua.getImage().length > 0) {
                    String base64Image = java.util.Base64.getEncoder().encodeToString(ua.getImage());
                    profile.setImage("data:image/png;base64," + base64Image);
                }
            } else {
                profile.setImage("/images/duck.png");
            }
            return ResponseEntity.ok(profile);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Admin not authenticated");
    }
    @PutMapping("/Updateprofile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String name,
            @RequestParam String mobile,
            @RequestParam String address,
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "dd-MM-yyyy") Date dob,
            @RequestParam(required = false) MultipartFile image) throws IOException {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token found");
        }
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUserName(token);
        Optional<Admin> adminOpt = adminRepo.findByName(username);
        if (adminOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }
        Admin admin = adminOpt.get();
        admin.setName(name);
        admin.setMobile(mobile);
        admin.setAddress(address);
        UpdateAdmin update = admin.getUpdateadmin();
        if (update == null) update = new UpdateAdmin();
        update.setDob(dob);
        if (image != null && !image.isEmpty()) {
            update.setImage(image.getBytes());
        }
        update.setAdmin(admin);
        admin.setUpdateadmin(update);
        adminRepo.save(admin);
        return ResponseEntity.ok("Profile updated successfully");
    }
    @GetMapping("/events/all")
    public ResponseEntity<List<EventsDto>> getAllEvents() {
        List<Events> events = eventsRepo.findAll();

        List<EventsDto> dtoList = events.stream().map(e -> {
            EventsDto dto = new EventsDto();
            dto.setId(e.getId());
            dto.setEventname(e.getEventname());
            dto.setLocation(e.getLocation());
            dto.setCapacity(e.getCapacity());
            dto.setPrice(e.getPrice());
            dto.setMobile(e.getMobile());
            dto.setDescription(e.getDescription());
            if (e.getImage() != null && e.getImage().length > 0) {
                String base64 = Base64.getEncoder().encodeToString(e.getImage());
                dto.setImage("data:image/jpeg;base64," + base64);
            } else {
                dto.setImage(null); 
            }
            return dto;
        }).toList();
        return ResponseEntity.ok(dtoList);
    }
    @PostMapping("/events/add")
    public ResponseEntity<?> addEvent(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("eventname") String eventname,
            @RequestParam("location") String location,
            @RequestParam("capacity") int capacity,
            @RequestParam("price") double price,
            @RequestParam("mobile") String mobile,
            @RequestParam("description") String description,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "No token found"));
            }
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Invalid token"));
            }
            Events event = new Events();
            event.setEventname(eventname);
            event.setLocation(location);
            event.setCapacity(capacity);
            event.setPrice(price);
            event.setMobile(mobile);
            event.setDescription(description);
            if (imageFile != null && !imageFile.isEmpty()) {
                event.setImage(imageFile.getBytes());
            }
            Events savedEvent = eventsRepo.save(event);
            return ResponseEntity.ok(Map.of(
                    "message", "Event added successfully",
                    "event", savedEvent
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Event not added! " + e.getMessage()));
        }
    }
    @DeleteMapping("/events/delete/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable int id) {
        Optional<Events> eventOpt = eventsRepo.findById(id);
        if (eventOpt.isPresent()) {
            eventsRepo.deleteById(id);
            return ResponseEntity.ok("Event deleted successfully!");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Event not found!");
        }
    }
   @GetMapping("/bookedevent")
   public ResponseEntity<?> doo(){
	   List<RequiredEvent> even= erepo.findAll();
	   List<RequiredEventDto> send = even.stream().map( k -> {
           RequiredEventDto dot = new RequiredEventDto();
          dot.setName(k.getName());
           dot.setEventname(k.getEventname());
           dot.setVenueprice(k.getVenueprice());
           dot.setFoodprice(k.getFoodprice());
           dot.setGuests(k.getGuests());
           dot.setLocation(k.getLocation());
           dot.setServices(k.getServices());
           dot.setServiceprice(k.getServiceprice());
           dot.setBudget(k.getBudget());
           dot.setId(k.getId());
           dot.setStatus(k.getStatus());
           return dot;
	   }).toList();
	   return ResponseEntity.ok(send);
   }
   @PutMapping("/updateeventstatus/{id}")
   @Transactional
   public ResponseEntity<?> updateEventStatus(
           @PathVariable int id,
           @RequestBody Map<String, String> body) {
       String status = body.get("status");
       RequiredEvent event = erepo.findById(id).orElse(null);
       if (event == null) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Event not found");
       }
       event.setStatus(status);
       System.out.println("Received status update: " + status + " for ID: " + id);
       erepo.save(event);
       return ResponseEntity.ok("Event " + status + " successfully");
   }
   @GetMapping("/customers")
   public ResponseEntity<List<CustomerDto>> getAllCustomers() {
       List<User> customers = repo.findAll();

       List<CustomerDto> dtoList = customers.stream().map(c -> {
           int age = 0;
           if (c.getUpdateuser() != null && c.getUpdateuser().getDob() != null) {
        	   try {
                   LocalDate dob = c.getUpdateuser().getDob().toInstant()
                                     .atZone(ZoneId.systemDefault())
                                     .toLocalDate();
                   age = Period.between(dob, LocalDate.now()).getYears();
               } catch (Exception e) {
                   System.out.println("Error parsing DOB for user " + c.getId() + ": " + e.getMessage());
               }
           }
           return new CustomerDto(c.getId(), c.getName(), c.getMobile(), c.getAddress(), age);
       }).toList();

       return ResponseEntity.ok(dtoList);
   }
}
