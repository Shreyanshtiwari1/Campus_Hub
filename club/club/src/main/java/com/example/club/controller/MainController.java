package com.example.club.controller;
import com.example.club.entity.Club;
import com.example.club.entity.Membership;
import com.example.club.entity.Post;
import com.example.club.entity.User;
import com.example.club.repository.ClubRepository;
import com.example.club.repository.MembershipRepository;
import com.example.club.repository.PostRepository;
import com.example.club.repository.UserRepository;
import com.example.club.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private UserRepository userRepository; // This connects the User table

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private ClubService clubService;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PostRepository postRepository;

    @GetMapping("/home")
    public String showHomePage(Model model, Principal principal) {
        if (principal != null) {
            User user = userRepository.findByEmail(principal.getName());
            model.addAttribute("currentUser", user != null ? user : new User());
        }

        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("posts", posts != null ? posts : new java.util.ArrayList<>());
        model.addAttribute("newPost", new Post());

        return "home";
    }

    @GetMapping("/clubs")
    public String showClubsPage(Model model, Principal principal) {
        // 1. Get current user for the Navbar
        User user = userRepository.findByEmail(principal.getName());
        model.addAttribute("currentUser", user);

        // 2. Get all clubs
        List<Club> allClubs = clubRepository.findAll();
        model.addAttribute("clubs", allClubs);

        return "clubs";
    }

    @GetMapping("/clubs/create")
    public String showCreateClubForm(Model model) {
        model.addAttribute("club", new Club());
        return "create-club";
    }

    @GetMapping("/profile/edit") // Make sure this matches the link in your navbar
    public String showEditProfile(Principal principal, Model model) {
        User user = userRepository.findByEmail(principal.getName());
        model.addAttribute("user", user);
        return "edit-profile"; // This must be the name of your HTML file (edit-profile.html)
    }

    @GetMapping("/profile/view/{id}")
    public String viewSpecificProfile(@PathVariable Long id, Model model) {
        User targetUser = userRepository.findById(id).orElseThrow();
        model.addAttribute("user", targetUser);

        // Fetch only APPROVED clubs for this user
        List<Membership> memberships = membershipRepository.findByStudent(targetUser);
        List<Membership> approvedClubs = memberships.stream()
                .filter(m -> "APPROVED".equals(m.getStatus()))
                .toList();

        model.addAttribute("enrolledClubs", approvedClubs);
        return "profile-view";
    }

    @GetMapping("/profile/{id}")
    public String viewProfile(@PathVariable Long id, Model model) {
        // 1. Find the user by ID
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Find all clubs this student has joined (APPROVED only)
        List<Membership> memberships = membershipRepository.findByStudent(user);
        // Filter the list to only show APPROVED ones
        List<Membership> approvedClubs = memberships.stream()
                .filter(m -> "APPROVED".equals(m.getStatus()))
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("enrolledClubs", approvedClubs);

        return "profile-view";
    }

    @GetMapping("/clubs/manage/{id}")
    public String manageClub(@PathVariable Long id, Model model, Principal principal) {
        Club club = clubRepository.findById(id).orElseThrow();

        // 1. Check if the logged-in user is the Faculty or the President
        User currentUser = userRepository.findByEmail(principal.getName());

        // 2. Fetch all PENDING requests for this club
        List<Membership> pendingRequests = membershipRepository.findByClubAndStatus(club, "PENDING");

        model.addAttribute("club", club);
        model.addAttribute("requests", pendingRequests);
        return "manage-club";
    }

    @GetMapping("/clubs/members/{id}")
    public String viewClubMembers(@PathVariable Long id, Model model) {
        Club club = clubRepository.findById(id).orElseThrow();

        List<Membership> members = membershipRepository.findByClubAndStatus(club, "APPROVED")
                .stream()
                .filter(java.util.Objects::nonNull) // This removes any null items
                .toList();

        model.addAttribute("club", club);
        model.addAttribute("members", members);
        return "view-members";
    }

    @PostMapping("/memberships/accept/{id}")
    public String acceptMember(@PathVariable Long id) {
        // 1. Find the membership first so we know which club it belongs to
        Membership membership = membershipRepository.findById(id).orElseThrow();
        Long clubId = membership.getClub().getId();

        // 2. Accept the student
        clubService.acceptStudent(id);

        // 3. Now 'clubId' is defined and works!
        return "redirect:/clubs/manage/" + clubId + "?approved";
    }

    @PostMapping("/clubs/create")
    public String createClub(@ModelAttribute("club") Club club, Principal principal) {
        // Get the logged-in Faculty user
        User faculty = userRepository.findByEmail(principal.getName());

        if (!"FACULTY".equals(faculty.getRole())) {
            return "redirect:/home?error=unauthorized";
        }

        club.setCreator(faculty);
        clubRepository.save(club);
        return "redirect:/clubs?success";
    }

    @PostMapping("/clubs/join/{clubId}")
    public String joinRequest(@PathVariable Long clubId, Principal principal) {
        // We just need the email from the principal
        String email = principal.getName();

        // Use the @Autowired clubService from the top of the class
        clubService.requestToJoin(email, clubId);

        return "redirect:/clubs?requested";
    }


    @PostMapping("/memberships/update-role/{id}")
    public String updateRole(@PathVariable Long id, @RequestParam String newRole) {
        // 1. Call the service to save the change
        clubService.updateMemberRole(id, newRole);

        // 2. Redirect back to a page with a success message
        // You might want to redirect back to the specific club's member list
        return "redirect:/home?roleUpdated";
    }

    @PostMapping("/post/upload")
    public String uploadPost(@ModelAttribute("newPost") Post post, Principal principal) {
        // 1. Safety Check: Don't save if the URL is empty
        if (post.getMediaUrl() == null || post.getMediaUrl().isEmpty()) {
            return "redirect:/home?error=empty_url";
        }

        User student = userRepository.findByEmail(principal.getName());
        post.setStudent(student);

        // 2. Set default media type if null
        String url = post.getMediaUrl().toLowerCase();
        if (url.contains(".mp4") || url.contains(".mov")) {
            post.setMediaType("VIDEO");
        } else {
            post.setMediaType("IMAGE");
        }

        postRepository.save(post);
        return "redirect:/home";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("user") User updatedUser, Principal principal) {
        User currentUser = userRepository.findByEmail(principal.getName());

        // Update only the allowed fields
        currentUser.setSkills(updatedUser.getSkills());
        currentUser.setProfilePhotoUrl(updatedUser.getProfilePhotoUrl());

        userRepository.save(currentUser);
        return "redirect:/profile/" + currentUser.getId();
    }

    @PostMapping("/memberships/remove/{id}")
    public String removeMember(@PathVariable Long id, @RequestParam Long clubId, Principal principal) {
        User currentUser = userRepository.findByEmail(principal.getName());

        // Hard check: If they aren't Faculty, kick them out!
        if (!"FACULTY".equals(currentUser.getRole())) {
            return "redirect:/home?error=unauthorized";
        }

        clubService.removeMember(id);
        return "redirect:/clubs/members/" + clubId + "?removed";
    }
}