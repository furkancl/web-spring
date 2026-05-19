package com.shadowfax.vacationbookingsystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shadowfax.vacationbookingsystem.model.Listing;
import com.shadowfax.vacationbookingsystem.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingService listingService;

    @GetMapping
    public ResponseEntity<List<Listing>> getAllListings() {
        try {
            return ResponseEntity.ok(listingService.getAllListings());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{listingId}")
    public ResponseEntity<Listing> getListingById(@PathVariable Long listingId) {
        Listing listing = listingService.getListingById(listingId);
        if (listing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(listing);
    }

    @GetMapping("/{listingId}/image")
    public ResponseEntity<byte[]> getListingImage(@PathVariable Long listingId) {
        byte[] image = listingService.getListingImage(listingId);
        if (image == null || image.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String contentType = listingService.getListingImageContentType(listingId);
        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                .body(image);
    }

    @PostMapping
    public ResponseEntity<?> createListing(
            @RequestParam("listing") String listingJson,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Listing listing = objectMapper.readValue(listingJson, Listing.class);

            if (imageFile != null && !imageFile.isEmpty()) {
                listing.setImageData(imageFile.getBytes());
                listing.setImageContentType(imageFile.getContentType());
            }

            Listing savedListing = listingService.createListing(listing);
            return new ResponseEntity<>(savedListing, HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{listingId}")
    public ResponseEntity<Listing> updateListing(@PathVariable Long listingId, @RequestBody Listing listingDetails) {
        try {
            Listing updatedListing = listingService.updateListing(listingId, listingDetails);
            if (updatedListing == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            return ResponseEntity.ok(updatedListing);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @DeleteMapping("/{listingId}")
    public ResponseEntity<String> deleteListing(@PathVariable Long listingId) {
        try {
            boolean isDeleted = listingService.deleteListing(listingId);
            if (!isDeleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Listing not found.");
            }
            return ResponseEntity.ok("Listing deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while deleting the listing.");
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Listing>> getListingsByUserId(@PathVariable Long userId) {
        try {
            List<Listing> listings = listingService.getListingsByUserId(userId);
            if (listings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            return ResponseEntity.ok(listings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
