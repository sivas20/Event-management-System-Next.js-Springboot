package com.example.demo.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dtos.RequiredEventDto;
import com.example.demo.dtos.UserProfileDto;
import com.example.demo.entities.customers.BookingEvent;
import com.example.demo.entities.customers.RequiredEvent;
import com.example.demo.entities.customers.UpdateUser;
import com.example.demo.entities.customers.User;
import com.example.demo.entities.jwtauthontication.Token;
import com.example.demo.repositories.BookingRepo;
import com.example.demo.repositories.RequiredEventRepo;
import com.example.demo.repositories.UserRepo;
import com.example.demo.services.TwilioService;

@RestController
@RequestMapping("/Customer")
@CrossOrigin(origins = "*")
public class CustomerController {
	
    private final UserRepo repo;
    private final BookingRepo brepo;
    private final RequiredEventRepo erepo;
    private final AuthenticationManager authManager;
    private final Token jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, String> otpStore = new HashMap<>();
	private TwilioService twilioService;
    public CustomerController(UserRepo repo, BookingRepo brepo,RequiredEventRepo erepo,
    		@Qualifier("authenticationManagerUser") AuthenticationManager authManager,
                              Token jwtUtil,
                              TwilioService twilioService,
                              @Qualifier("passwordEncoderUser") PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.brepo=brepo;
        this.erepo=erepo;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.twilioService = twilioService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (repo.existsByMobile(user.getMobile())) {
            return ResponseEntity.badRequest().body("User already exists with this mobile number!");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = repo.save(user);
        return ResponseEntity.ok(Map.of(
                "message", "User registered successfully",
                "id", savedUser.getId(),
                "name", savedUser.getName()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginData) {
        Optional<User> userOpt = repo.findByName(loginData.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not found!");
        }
        User dbUser = userOpt.get();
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
    public ResponseEntity<?> profiledata(@RequestHeader("Authorization") String authHeader){
    	if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token found");
        }
    	String token1 = authHeader.substring(7);
        if (!jwtUtil.validateToken(token1)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }
        String uname = jwtUtil.extractUserName(token1);
        Optional<User> User1 = repo.findByName(uname);
        if(User1.isPresent()) {
        	User uk = User1.get();
        	uk.setPassword(null);
        	uk.setRole(null);
        	UserProfileDto dto=new UserProfileDto();
        	dto.setId(uk.getId());
        	dto.setName(uname);
        	dto.setMobile(uk.getMobile());
        	dto.setAddress(uk.getAddress());
        	if(uk.getUpdateuser() != null) {
        		UpdateUser uu = uk.getUpdateuser();
        		dto.setFullname(uu.getFullname());
        		dto.setDob(uu.getDob());
        		dto.setGender(uu.getGender());
        		if(uu.getImage() !=null && uu.getImage().length > 0) {
        			String base64Image = java.util.Base64.getEncoder().encodeToString(uu.getImage());
        			dto.setImage("data:image/png;base64," +base64Image);
        		}
            }
        	else {
        		dto.setImage("/images/duck.png");
        	}
        	return ResponseEntity.ok(dto);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User Not Authenticated !");
    }
    @PutMapping("/Updateprofile")
    public ResponseEntity<?> upProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String fullname,
            @RequestParam String mobile,
            @RequestParam String gender,
            @RequestParam String address,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "dd-MM-yyyy") Date dob,
            @RequestParam(required = false) MultipartFile image) throws IOException {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token found");
        }
        String token = authHeader.substring(7);
        String uname = jwtUtil.extractUserName(token);
        Optional<User> userOpt = repo.findByName(uname);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        User ur = userOpt.get();
        ur.setMobile(mobile);
        ur.setAddress(address);
        UpdateUser updateUser = ur.getUpdateuser();
        if (updateUser == null) {
            updateUser = new UpdateUser();
            updateUser.setUser(ur);
        }
        updateUser.setFullname(fullname);
        updateUser.setName(uname);
        updateUser.setDob(dob);
        updateUser.setGender(gender);
        if (image != null && !image.isEmpty()) {
            updateUser.setImage(image.getBytes());
        } else if (updateUser.getImage() == null) {
            updateUser.setImage(null);
        }
        ur.setUpdateuser(updateUser);
        repo.save(ur);
        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "name", ur.getName(),
                "mobile", ur.getMobile()
        ));
    }
    @GetMapping("/bookedhistory")
    public ResponseEntity<?> history(@RequestHeader(value = "Authorization", required = false) String auth) {
        try {
            if (auth == null || !auth.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token provided");
            }
            String token = auth.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }
            String username = jwtUtil.extractUserName(token);
            Optional<User> optionalUser = repo.findByName(username);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
            User user = optionalUser.get();
            List<BookingEvent> bookings = brepo.findByUserId(user.getId());
            List<Map<String, Object>> bookingList = new ArrayList<>();

            for (BookingEvent b : bookings) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("id", b.getId());
                map.put("eventId", b.getEventid());
                map.put("eventName", b.getEventname());
                map.put("location", b.getLocation());
                map.put("description", b.getDescription());
                map.put("eventDate", b.getEventdate());
                map.put("eventTime", b.getEventtime());
                map.put("guests", b.getGuests());
                map.put("price", b.getPrice());
                map.put("paymentStatus", b.getPaymentStatus());
                map.put("paymentType", b.getPaymentType());
                map.put("bookingDate", b.getBookingDate());
                bookingList.add(map);
            }
            return ResponseEntity.ok(bookingList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching booking history: " + e.getMessage());
        }
    }
    @PostMapping("/bookevent")
    public ResponseEntity<?> bookEvent(
            @RequestBody Map<String, Object> requestBody,
            @RequestHeader(value = "Authorization", required = false) String Token) {
        try {
            if (Token == null || !Token.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing token");
            }
            String ten = Token.substring(7);
            if (!jwtUtil.validateToken(ten)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }
            String username = jwtUtil.extractUserName(ten);
            Optional<User> userOpt = repo.findByName(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
            User user = userOpt.get();
            RequiredEvent re = new RequiredEvent();
            re.setName(user.getName());
            re.setEventname((String) requestBody.get("eventName"));
            re.setVenueprice(Double.parseDouble(requestBody.get("venuePrice").toString()));
            re.setLocation((String) requestBody.get("location"));
            re.setGuests(((Number) requestBody.get("guests")).intValue());
            re.setFoodprice((int) requestBody.get("foodPricePerPlate"));
            re.setBudget(Double.parseDouble(requestBody.get("estimatedBudget").toString()));
            List<String> Service = (List<String>) requestBody.get("additionalServices");
            if (Service != null && !Service.isEmpty()) {
                re.setServices(String.join(", ", Service));
                Map<String, Integer> serviceCosts = Map.of(
                    "Catering", 5000,
                    "Decoration", 10000,
                    "Photography", 15000,
                    "Music/Band", 20000
                );
                double totalServiceCost = Service.stream()
                        .mapToDouble(s -> serviceCosts.getOrDefault(s, 0))
                        .sum();
                re.setServiceprice(totalServiceCost);
            }
            else {
                re.setServices("None");
                re.setServiceprice(0);
            }
            re.setUser(user);
            erepo.save(re);
            return ResponseEntity.ok(Map.of(
                    "message", "Booking saved successfully",
                    "data", re
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/bookedcount")
    public ResponseEntity<?> getBookedCount(@RequestHeader("Authorization") String tokenHeader) {
        try {
            if (tokenHeader == null || !tokenHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token found");
            }

            String token = tokenHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            String username = jwtUtil.extractUserName(token);
            Optional<User> optionalUser = repo.findByName(username);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            User user = optionalUser.get();
            long eventCount = brepo.countByUser(user);

            Map<String, Object> res = new HashMap<>();
            res.put("eventCount", eventCount);

            return ResponseEntity.ok(res);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching booking count");
        }
    }
    @GetMapping("/bookedevent")
    public ResponseEntity<?> doo(@RequestHeader(value = "Authorization", required = false) String auth) {
        try {
            if (auth == null || !auth.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No token provided");
            }
            String token = auth.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }
            String username = jwtUtil.extractUserName(token);
            Optional<User> optionalUser = repo.findByName(username);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
            User user = optionalUser.get();
            
            // Get RequiredEvents for the current user only
            List<RequiredEvent> even = erepo.findByUser(user);
            List<RequiredEventDto> send = even.stream()
            	    .map(k -> {
            	        try {
            	            RequiredEventDto dot = new RequiredEventDto();
            	            dot.setId(k.getId()); // Add id field for frontend filtering
            	            dot.setEventname(k.getEventname());
            	            dot.setVenueprice(k.getVenueprice());
            	            dot.setFoodprice(k.getFoodprice());
            	            dot.setGuests(k.getGuests());
            	            dot.setLocation(k.getLocation());
            	            dot.setServices(k.getServices());
            	            dot.setServiceprice(k.getServiceprice());
            	            dot.setBudget(k.getBudget());
            	            dot.setStatus(k.getStatus());
            	            return dot;
            	        } catch (Exception ex) {
            	            System.err.println("Error mapping event: " + k.getEventname() + " -> " + ex.getMessage());
            	            return null;
            	        }
            	    })
            	    .filter(Objects::nonNull).toList();

            return ResponseEntity.ok(send);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/sendOtp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        if (mobile == null || mobile.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mobile number is required"));
        }
        if (!mobile.startsWith("+91")) {
            mobile = "+91" + mobile;
        }
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        otpStore.put(mobile, otp);
        String message = "Your verification code is: " + otp;
        twilioService.sendSms(mobile, message); 
        System.out.println("Sent OTP: " + otp + " for " + mobile);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully to " + mobile));
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String mobile1 = request.get("mobile");
        String otp1 = request.get("otp");
        if (mobile1 == null || otp1 == null) {
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Missing mobile or OTP"));
        }
        System.out.println("✅ recieved OTP: " + otp1 + " for " + mobile1);
        if (!mobile1.startsWith("+91")) {
            mobile1 = "+91" + mobile1;
        }
        String storedOtp = otpStore.get(mobile1);
        System.out.println("Verifying OTP for " + mobile1 + ": entered=" + otp1 + ", stored=" + storedOtp);
        if (storedOtp != null && storedOtp.trim().equals(otp1.trim())) {
            otpStore.remove(mobile1);
            return ResponseEntity.ok(Map.of("verified", true, "message", "OTP verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid or expired OTP"));
        }
    }

    @PostMapping("/resetpassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        try {
            String mobile = body.get("mobile");
            String newPassword = body.get("newPassword");
            if (mobile == null || newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid request data"));
            }
            if (!mobile.startsWith("+91")) {
                mobile = "+91" + mobile;
            }
            String mob = mobile.replaceAll("\\D","");
            if(mob.length() > 10) {
            	mob = mob.substring(mob.length() - 10);
            }
            Optional<User> userOpt = repo.findByMobile(mob);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found"));
            }
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            repo.save(user);
            return ResponseEntity.ok(Map.of("message", "Password reset successful!"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error resetting password"));
        }
    }
}