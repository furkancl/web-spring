package com.shadowfax.vacationbookingsystem.service;

import com.shadowfax.vacationbookingsystem.model.Listing;
import com.shadowfax.vacationbookingsystem.model.User;
import com.shadowfax.vacationbookingsystem.repository.ListingRepository;
import com.shadowfax.vacationbookingsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ListingService {

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;


    // Get all listings
    public List<Listing> getAllListings() {
        return listingRepository.findAll();
    }

    // Get listing by ID
    public Listing getListingById(Long listingId) {
        return listingRepository.findById(listingId).orElse(null);
    }

    public Listing createListing(Listing listing) {
        Long userId = listing.getUserId();
        if (userId == null && listing.getUser() != null) {
            userId = listing.getUser().getId();
        }
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        // user iliskisi insertable=false oldugu icin yazma userId uzerinden yapilir.
        listing.setUserId(userId);
        listing.setUser(null);
        return listingRepository.save(listing);
    }

    // Update a listing
    public Listing updateListing(Long listingId, Listing listingDetails) {
        Listing existingListing = listingRepository.findById(listingId).orElse(null);
        if (existingListing != null) {
            existingListing.setTitle(listingDetails.getTitle());
            existingListing.setDescription(listingDetails.getDescription());
            existingListing.setCategory(listingDetails.getCategory());
            existingListing.setRoomCount(listingDetails.getRoomCount());
            existingListing.setBathroomCount(listingDetails.getBathroomCount());
            existingListing.setGuestCount(listingDetails.getGuestCount());
            existingListing.setLocation(listingDetails.getLocation());
            existingListing.setPrice(listingDetails.getPrice());
            if (listingDetails.getImageData() != null && listingDetails.getImageData().length > 0) {
                existingListing.setImageData(listingDetails.getImageData());
                existingListing.setImageContentType(listingDetails.getImageContentType());
            }
            return listingRepository.save(existingListing);
        }
        return null;
    }

    // Delete a listing
    public boolean deleteListing(Long listingId) {
        Listing listing = listingRepository.findById(listingId).orElse(null);
        if (listing != null) {
            listingRepository.delete(listing);
            return true;
        }
        return false;
    }

    public byte[] getListingImage(Long listingId) {
        Listing listing = listingRepository.findById(listingId).orElse(null);
        return listing != null ? listing.getImageData() : null;
    }

    public String getListingImageContentType(Long listingId) {
        Listing listing = listingRepository.findById(listingId).orElse(null);
        return listing != null ? listing.getImageContentType() : null;
    }

    public List<Listing> getListingsByUserId(Long userId) {
        try {
            return listingRepository.findByUserId(userId);
        } catch (Exception e) {
            // Hata günlüğü
            throw new RuntimeException("Error retrieving listings for user: " + userId, e);
        }
    }

}
