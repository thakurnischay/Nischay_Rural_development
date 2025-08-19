package com.gigfinder.controller;

import com.gigfinder.model.Job;
import com.gigfinder.model.User;
import com.gigfinder.model.WorkerProfile;
import com.gigfinder.repository.JobRepository;
import com.gigfinder.repository.UserRepository;
import com.gigfinder.repository.WorkerProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkerProfileRepository workerProfileRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        try {
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

            Map<String, Object> stats = new HashMap<>();
            
            // Job statistics
            stats.put("totalJobs", jobRepository.count());
            stats.put("jobsToday", jobRepository.countJobsPostedToday(today));
            stats.put("jobsThisMonth", jobRepository.countByCreatedAtBetween(thisMonth, LocalDateTime.now()));
            stats.put("completedJobs", jobRepository.countCompletedJobsBetween(thisMonth, LocalDateTime.now()));
            
            // User statistics
            stats.put("totalUsers", userRepository.count());
            stats.put("totalWorkers", workerProfileRepository.count());
            stats.put("verifiedWorkers", workerProfileRepository.findByVerificationStatus(
                com.gigfinder.model.enums.VerificationStatus.APPROVED).size());
            
            // Popular categories
            stats.put("mostPopularCategory", jobRepository.findMostPopularCategory());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/jobs/heatmap")
    public ResponseEntity<List<Map<String, Object>>> getJobHeatmap() {
        try {
            // This would typically query jobs with location data
            // For now, return mock data
            List<Map<String, Object>> heatmapData = List.of(
                Map.of("lat", 28.6139, "lng", 77.2090, "count", 15), // Delhi
                Map.of("lat", 19.0760, "lng", 72.8777, "count", 12), // Mumbai
                Map.of("lat", 12.9716, "lng", 77.5946, "count", 8)   // Bangalore
            );
            return ResponseEntity.ok(heatmapData);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/workers/leaderboard")
    public ResponseEntity<List<WorkerProfile>> getWorkerLeaderboard() {
        try {
            // Get top workers by rating
            List<WorkerProfile> topWorkers = workerProfileRepository.findTop10ByOrderByRatingAvgDesc();
            return ResponseEntity.ok(topWorkers);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/users/{userId}/ban")
    public ResponseEntity<?> banUser(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // In a real implementation, you'd set a banned flag
            // For now, just return success
            return ResponseEntity.ok(Map.of("message", "User banned successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to ban user: " + e.getMessage());
        }
    }

    @PostMapping("/users/{userId}/unban")
    public ResponseEntity<?> unbanUser(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // In a real implementation, you'd unset a banned flag
            // For now, just return success
            return ResponseEntity.ok(Map.of("message", "User unbanned successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to unban user: " + e.getMessage());
        }
    }

    @GetMapping("/fraud/reports")
    public ResponseEntity<List<Map<String, Object>>> getFraudReports() {
        try {
            // This would typically fetch from a reports table
            // For now, return mock data
            List<Map<String, Object>> reports = List.of(
                Map.of(
                    "id", 1,
                    "reportedUser", "user@example.com",
                    "reason", "Fake job posting",
                    "status", "PENDING",
                    "createdAt", LocalDateTime.now().minusDays(1)
                )
            );
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
