package com.example.club.service;
import com.example.club.entity.Club;
import com.example.club.entity.Membership;
import com.example.club.entity.User;
import com.example.club.repository.ClubRepository;
import com.example.club.repository.MembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClubService {

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired // <--- ADD THIS LINE
    private com.example.club.repository.UserRepository userRepository;

    // Logic for a student to request to join a club
    public void requestToJoin(String email, Long clubId) {
        User student = userRepository.findByEmail(email);
        Club club = clubRepository.findById(clubId).orElseThrow();

        // 1. Check if the student is already a member or has a pending request
        boolean alreadyExists = membershipRepository.existsByStudentAndClub(student, club);

        if (!alreadyExists) {
            Membership membership = new Membership();
            membership.setStudent(student);
            membership.setClub(club);
            membership.setRoleInClub("MEMBER");
            membership.setStatus("PENDING");
            membershipRepository.save(membership);
        }
    }

    // Logic for Faculty/President to accept a student
    public void acceptStudent(Long membershipId) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        membership.setStatus("APPROVED");
        membershipRepository.save(membership);
    }

    public void updateMemberRole(Long membershipId, String newRole) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new RuntimeException("Membership not found"));

        membership.setRoleInClub(newRole); // Using your correct field name!
        membershipRepository.save(membership);
    }

    public void removeMember(Long membershipId) {
        membershipRepository.deleteById(membershipId);
    }
}