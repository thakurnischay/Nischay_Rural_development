package com.gigfinder.controller;

import com.gigfinder.dto.JobRequestDTO;
import com.gigfinder.dto.JobResponseDTO;
import com.gigfinder.dto.RatingDTO;
import com.gigfinder.dto.RatingResponseDTO;
import com.gigfinder.dto.ReportDTO;
import com.gigfinder.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    
    @Autowired
    private JobService jobService;
    
    @PostMapping
    public ResponseEntity<JobResponseDTO> createJob(@RequestBody JobRequestDTO request) {
        try {
            JobResponseDTO response = jobService.createJob(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllOpenJobs() {
        List<JobResponseDTO> jobs = jobService.getAllOpenJobs();
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/me")
    public ResponseEntity<List<JobResponseDTO>> getMyJobs() {
        try {
            List<JobResponseDTO> jobs = jobService.getMyJobs();
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<JobResponseDTO> getJobById(@PathVariable Long id) {
        try {
            JobResponseDTO job = jobService.getJobById(id);
            return ResponseEntity.ok(job);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/accept")
    public ResponseEntity<JobResponseDTO> acceptJob(@PathVariable Long id) {
        try {
            JobResponseDTO response = jobService.acceptJob(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error accepting job " + id + ": " + e.getMessage());
            e.printStackTrace();
            
            // Return a more specific error response
            if (e.getMessage().contains("Job not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Worker profile not found")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
            } else if (e.getMessage().contains("Job is not available")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
    }
    
    @PutMapping("/{id}/start")
    public ResponseEntity<JobResponseDTO> startJob(@PathVariable Long id) {
        try {
            JobResponseDTO response = jobService.startJob(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error starting job " + id + ": " + e.getMessage());
            e.printStackTrace();
            
            // Return a more specific error response
            if (e.getMessage().contains("Job not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Not authorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
            } else if (e.getMessage().contains("Job cannot be started")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<JobResponseDTO> completeJob(@PathVariable Long id) {
        try {
            JobResponseDTO response = jobService.completeJob(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error completing job " + id + ": " + e.getMessage());
            e.printStackTrace();
            
            // Return a more specific error response
            if (e.getMessage().contains("Job not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Not authorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
            } else if (e.getMessage().contains("Job cannot be completed")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
    }
    
    @PostMapping("/{id}/rating")
    public ResponseEntity<?> rateJob(@PathVariable Long id, @Valid @RequestBody RatingDTO ratingDTO) {
        try {
            String message = jobService.rateJob(id, ratingDTO);
            return ResponseEntity.ok(Map.of("message", message));
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error rating job " + id + ": " + e.getMessage());
            e.printStackTrace();
            
            // Return a more specific error response
            if (e.getMessage().contains("Job not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Not authorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
            } else if (e.getMessage().contains("Job cannot be rated")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
    }
    
    @PostMapping("/reports")
    public ResponseEntity<?> reportUser(@Valid @RequestBody ReportDTO reportDTO) {
        try {
            String message = jobService.reportUser(reportDTO);
            return ResponseEntity.ok(Map.of("message", message));
        } catch (Exception e) {
            // Log the actual error for debugging
            System.err.println("Error reporting user: " + e.getMessage());
            e.printStackTrace();
            
            // Return a more specific error response
            if (e.getMessage().contains("User not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Cannot report yourself")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Cannot report yourself"));
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<JobResponseDTO>> getNearbyJobs(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10.0") Double radiusKm) {
        try {
            List<JobResponseDTO> jobs = jobService.getNearbyJobs(latitude, longitude, radiusKm);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/ratings")
    public ResponseEntity<?> getRatingHistory() {
        try {
            List<RatingResponseDTO> ratings = jobService.getRatingHistory();
            return ResponseEntity.ok(ratings);
        } catch (Exception e) {
            System.err.println("Error fetching rating history: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<JobResponseDTO> jobs = jobService.searchJobs(location, category, minPrice, maxPrice, status, page, size);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error searching jobs: " + e.getMessage());
        }
    }
}
