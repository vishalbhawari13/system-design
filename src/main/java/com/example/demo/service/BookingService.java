package com.example.demo.service;


import com.example.demo.entity.Booking;
import com.example.demo.repository.BookingRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepo bookingRepo;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    //booking
    public Booking createBooking( Booking booking)
    {

        if(bookingRepo.existsByEmail(booking.getEmail())){
            throw  new RuntimeException("Email Already Exists");
        }
        booking.setPassword(encoder.encode(booking.getPassword()));
        return bookingRepo.save(booking);
    }

    public Page<Booking> getAllBooking(Pageable pageable)
    {

        return bookingRepo.findAll(pageable);
    }

    public boolean emailExists(String email)
    {

        return bookingRepo.existsByEmail(email);
    }

    public Booking findByEmail(String email)
    {
        return bookingRepo.findByEmail(email).orElseThrow(()->new RuntimeException("User not fount"));
    }
}
