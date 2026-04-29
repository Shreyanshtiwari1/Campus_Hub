package com.example.club.entity;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    private String role; // Values: "STUDENT" or "FACULTY"

    @Column(unique = true)
    private String facultyUniqueId; // Only used if role is FACULTY

    private String skills; // e.g., "Java, Python, Apex"
    private String profilePhotoUrl;

    // Default Constructor (Required by JPA)
    public User() {}

    // Getters and Setters (Right-click in IDE -> Generate -> Getter and Setter)
    // ...

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFacultyUniqueId() {
        return facultyUniqueId;
    }

    public void setFacultyUniqueId(String facultyUniqueId) {
        this.facultyUniqueId = facultyUniqueId;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }

    public void setProfilePhotoUrl(String profilePhotoUrl) {
        this.profilePhotoUrl = profilePhotoUrl;
    }
}