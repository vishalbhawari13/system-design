package com.example.demo.controller;


import com.example.demo.config.JwtUtil;
import com.example.demo.dto.BookingRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.entity.Booking;
import com.example.demo.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;



@RestController
@RequestMapping("/api")
public class AppController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${INSTANCE_NAME:unknown}")
    private String instance;

    @GetMapping("/health")
    public String checker() {
        return "Running from instance: " + instance;
    }


    @GetMapping("/all-user")
    public ResponseEntity<?> getAllUser(@RequestParam int page,@RequestParam int size)
    {
        Pageable pageable = PageRequest.of(page,size);
        return ResponseEntity.ok(bookingService.getAllBooking(pageable));
    }


    @PostMapping("/user-save")
    public ResponseEntity<?> saveUser(@Valid @RequestBody BookingRequest request)
    {
        try{
            Booking booking = new Booking();
            booking.setEmail(request.getEmail());
            booking.setPassword(request.getPassword());
            return ResponseEntity.ok(bookingService.createBooking(booking));
        }
        catch (Exception e)
        {
            return ResponseEntity.badRequest().body("Email Already Exists");
        }


    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request)
    {
        Booking booking = bookingService.findByEmail(request.getEmail());

        if(!new BCryptPasswordEncoder().matches(request.getPassword(),booking.getPassword())) {
            throw new RuntimeException("Invalid Password");
        }

        String token = jwtUtil.generateToken(booking.getEmail());
        return ResponseEntity.ok(token);
    }


}
