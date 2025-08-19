package com.gigfinder.repository;

import com.gigfinder.model.User;
import com.gigfinder.model.WorkerProfile;
import com.gigfinder.model.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkerProfileRepository extends JpaRepository<WorkerProfile, Long> {
    Optional<WorkerProfile> findByUser(User user);
    
    @Query("SELECT w FROM WorkerProfile w WHERE w.isAvailable = true " +
           "AND (:category IS NULL OR w.skills LIKE %:category%) " +
           "AND (:latitude IS NULL OR :longitude IS NULL OR " +
           "w.locationLat BETWEEN :minLat AND :maxLat " +
           "AND w.locationLng BETWEEN :minLon AND :maxLon)")
    List<WorkerProfile> findAvailableWorkers(
        @Param("category") String category,
        @Param("latitude") Double latitude,
        @Param("longitude") Double longitude,
        @Param("radiusKm") Double radiusKm);
    List<WorkerProfile> findByVerificationStatus(VerificationStatus status);
    List<WorkerProfile> findBySkillsContaining(String skill);
    
    List<WorkerProfile> findTop10ByOrderByRatingAvgDesc();
}
