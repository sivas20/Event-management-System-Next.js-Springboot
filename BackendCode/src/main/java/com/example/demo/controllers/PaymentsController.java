package com.example.demo.controllers;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entities.admin.Events;
import com.example.demo.entities.customers.BookingEvent;
import com.example.demo.entities.customers.PaymentRequest;
import com.example.demo.entities.customers.User;
import com.example.demo.entities.jwtauthontication.Token;
import com.example.demo.repositories.BookingRepo;
import com.example.demo.repositories.EventsRepo;
import com.example.demo.repositories.RequiredEventRepo;
import com.example.demo.repositories.UserRepo;
import com.example.demo.services.TwilioService;

@RestController
@RequestMapping("/payment")
public class PaymentsController {

    private final TwilioService twilioService;
    private final EventsRepo erepo;
    private final UserRepo urepo;
    private final RequiredEventRepo krepo;
    private final BookingRepo brepo;
    private final Token jwtUtil;
    private final Map<String, String> otpStore = new HashMap<>();

    public PaymentsController(
    		TwilioService twilioService,
    		EventsRepo erepo,
    		RequiredEventRepo krepo,
    		Token jwtUtil,
            UserRepo urepo,
            BookingRepo brepo) {
        this.twilioService = twilioService;
        this.erepo = erepo;
        this.krepo=krepo;
        this.jwtUtil = jwtUtil;
        this.urepo = urepo;
        this.brepo = brepo;
    }

    @PostMapping("/sendOtp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");

        if (mobile == null || mobile.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mobile number is required"));
        }

        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        otpStore.put(mobile, otp);

        String message = "Your verification code is: " + otp;
        twilioService.sendSms("+91" + mobile, message);

        return ResponseEntity.ok(Map.of("message", "OTP sent successfully to +91" + mobile));
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String mobile = request.get("mobile");
        String otp = request.get("otp");

        String storedOtp = otpStore.get(mobile);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStore.remove(mobile);
            return ResponseEntity.ok(Map.of("verified", true, "message", "OTP verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid or expired OTP"));
        }
    }
    @PostMapping("/confirmPayment")
    public ResponseEntity<?> confirmPayment(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody PaymentRequest pay) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "No token provided"));
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid token"));
            }

            String username = jwtUtil.extractUserName(token);
            User user = urepo.findByName(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Determine booking type
            String type = (pay.getType() != null) ? pay.getType() : "admin";
            
            String eventName = pay.getEventname();
            String location = pay.getLocation();
            String description = pay.getDescription();
            double finalPrice = pay.getPrice();
            
            // Handle different booking types
            if (type.equalsIgnoreCase("budget") || type.equalsIgnoreCase("required")) {
                // Budget/RequiredEvent booking - use data from payment request
                eventName = pay.getEventname() != null ? pay.getEventname() : "";
                location = pay.getLocation() != null ? pay.getLocation() : "";
                description = pay.getDescription() != null ? pay.getDescription() : "Budget estimation booking";
                // Use venueprice if available, otherwise use price
                finalPrice = (pay.getVenueprice() != null && pay.getVenueprice() > 0) 
                    ? pay.getVenueprice() 
                    : pay.getPrice();
            } else if (type.equalsIgnoreCase("admin")) {
                // Admin event booking - fetch from Events table if eventId > 0
                if (pay.getEventId() > 0) {
                    Events adminEvent = erepo.findById(pay.getEventId())
                            .orElse(null);
                    if (adminEvent != null) {
                        eventName = adminEvent.getEventname();
                        location = adminEvent.getLocation();
                        description = adminEvent.getDescription() != null 
                            ? adminEvent.getDescription() 
                            : "Complete event package with all services";
                        finalPrice = adminEvent.getPrice();
                    }
                } else {
                    // Use data from payment request if eventId is 0
                    eventName = pay.getEventname() != null ? pay.getEventname() : "";
                    location = pay.getLocation() != null ? pay.getLocation() : "";
                    finalPrice = pay.getPrice();
                }
            }

            // Check for existing bookings on same date (only for admin events with eventId > 0)
            if (type.equalsIgnoreCase("admin") && pay.getEventId() > 0) {
                List<BookingEvent> existing = brepo.findByEventidAndEventdate(
                        pay.getEventId(),
                        pay.getEventDate()
                );
                if (!existing.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("error", "This event is already booked on the same date. Please choose another date."));
                }
            }

            // Parse eventtime from string format "HH:mm:00" to LocalTime
            LocalTime eventTime = null;
            if (pay.getEventtime() != null && !pay.getEventtime().isEmpty()) {
                try {
                    String timeStr = pay.getEventtime();
                    // Remove seconds if present (format: "HH:mm:00" or "HH:mm")
                    if (timeStr.length() > 5) {
                        timeStr = timeStr.substring(0, 5);
                    }
                    String[] parts = timeStr.split(":");
                    if (parts.length >= 2) {
                        eventTime = LocalTime.of(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1])
                        );
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing eventtime: " + e.getMessage());
                    // Default to current time if parsing fails
                    eventTime = LocalTime.now();
                }
            } else {
                eventTime = LocalTime.now();
            }

            // Create new booking record
            BookingEvent booking = new BookingEvent();
            booking.setEventid(pay.getEventId());
            booking.setEventname(eventName);
            booking.setLocation(location);
            booking.setEventdate(pay.getEventDate());
            booking.setDescription(description);
            booking.setGuests(pay.getGuests());
            booking.setEventtime(eventTime);
            booking.setPrice(finalPrice);
            booking.setPaymentType(pay.getPaymentType());
            booking.setPaymentStatus("SUCCESS");
            booking.setBookingDate(LocalDateTime.now());
            booking.setUser(user);
            booking.setName(user.getName());
            
            // Link to Events entity if it's an admin event
            if (type.equalsIgnoreCase("admin") && pay.getEventId() > 0) {
                Events adminEvent = erepo.findById(pay.getEventId()).orElse(null);
                if (adminEvent != null) {
                    booking.setEvent(adminEvent);
                }
            }

            // Save booking
            brepo.save(booking);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment confirmed and booking saved successfully!");
            response.put("eventName", eventName);
            response.put("eventType", type);
            response.put("bookedBy", user.getName());
            response.put("price", finalPrice);
            response.put("date", pay.getEventDate());
            response.put("time", pay.getEventtime());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error saving booking: " + e.getMessage()));
        }
    }
}
