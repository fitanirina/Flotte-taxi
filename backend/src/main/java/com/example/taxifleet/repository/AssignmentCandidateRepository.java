package com.example.taxifleet.repository;

import com.example.taxifleet.entity.AssignmentCandidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentCandidateRepository extends JpaRepository<AssignmentCandidate, Long> {

    /** Candidats journalisés pour une course, du mieux classé au moins bien classé. */
    List<AssignmentCandidate> findByRideIdOrderByCandidateRankAsc(Long rideId);
}
