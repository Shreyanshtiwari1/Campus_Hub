package com.example.club.repository;

import com.example.club.entity.Membership;
import com.example.club.entity.User;
import com.example.club.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {

    // ADD THIS LINE: It fixes the "Cannot resolve method" error in ClubService
    boolean existsByStudentAndClub(User student, Club club);

    // Find all memberships for a specific student (to show on their profile)
    List<Membership> findByStudent(User student);

    // Find all pending requests for a specific club (for Faculty/President to approve)
    List<Membership> findByClubAndStatus(Club club, String status);
}