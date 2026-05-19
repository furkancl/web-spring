package com.shadowfax.vacationbookingsystem.service;

import com.shadowfax.vacationbookingsystem.model.Listing;
import com.shadowfax.vacationbookingsystem.model.Reservation;
import com.shadowfax.vacationbookingsystem.model.User;
import com.shadowfax.vacationbookingsystem.repository.ListingRepository;
import com.shadowfax.vacationbookingsystem.repository.ReservationRepository;
import com.shadowfax.vacationbookingsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    // Create a new reservation
    public Reservation createReservation(Reservation reservation) {
        if (reservation.getUserId() == null || reservation.getListingId() == null) {
            throw new IllegalArgumentException("userId and listingId are required");
        }
        if (reservation.getStartDate() == null || reservation.getEndDate() == null) {
            throw new IllegalArgumentException("startDate and endDate are required");
        }
        if (!reservation.getEndDate().isAfter(reservation.getStartDate())) {
            throw new IllegalArgumentException("endDate must be after startDate");
        }

        Optional<User> userOptional = userRepository.findById(reservation.getUserId());
        Optional<Listing> listingOptional = listingRepository.findById(reservation.getListingId());

        if (userOptional.isEmpty() || listingOptional.isEmpty()) {
            throw new IllegalArgumentException("User or Listing not found");
        }

        // iliskiler insertable=false oldugu icin yazma userId/listingId uzerinden yapilir.
        reservation.setUser(null);
        reservation.setListing(null);

        return reservationRepository.save(reservation);
    }

    // Get all reservations
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // Get reservation by id
    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    // Update an existing reservation
    public Reservation updateReservation(Long id, Reservation reservationDetails) {
        Optional<Reservation> reservationOptional = reservationRepository.findById(id);
        if (reservationOptional.isPresent()) {
            Reservation reservation = reservationOptional.get();
            if (reservationDetails.getUserId() != null) reservation.setUserId(reservationDetails.getUserId());
            if (reservationDetails.getListingId() != null) reservation.setListingId(reservationDetails.getListingId());
            if (reservationDetails.getStartDate() != null) reservation.setStartDate(reservationDetails.getStartDate());
            if (reservationDetails.getEndDate() != null) reservation.setEndDate(reservationDetails.getEndDate());
            if (reservationDetails.getTotalPrice() != null) reservation.setTotalPrice(reservationDetails.getTotalPrice());
            return reservationRepository.save(reservation);
        }
        return null;
    }

    // Delete a reservation
    public boolean deleteReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            return false;
        }
        reservationRepository.deleteById(id);
        return true;
    }

    public List<Reservation> getReservationsByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    // Get reservations for a specific listing
    public List<Reservation> getReservationsByListingId(Long listingId) {
        return reservationRepository.findByListingId(listingId);
    }
}
