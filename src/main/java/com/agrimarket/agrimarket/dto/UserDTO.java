package com.agrimarket.agrimarket.dto;


import com.agrimarket.agrimarket.entity.Buyer;
import com.agrimarket.agrimarket.entity.Farmer;
import com.agrimarket.agrimarket.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UserDTO {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private User.Role role;
    private Boolean emailVerified;
    private Boolean isActive;
    private String profileImageUrl;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // Farmer-specific fields
    private String farmName;
    private String farmAddress;
    private BigDecimal farmSize;
    private Integer farmingExperience;
    private Boolean organicCertified;
    private Boolean verified;

    // Buyer-specific fields
    private Integer loyaltyPoints;

    // Default constructor
    public UserDTO() {}

    // Constructor from User entity
    public UserDTO(User user) {
        if (user != null) {
            this.id = user.getId();
            this.email = user.getEmail();
            this.firstName = user.getFirstName();
            this.lastName = user.getLastName();
            this.phoneNumber = user.getPhoneNumber();
            this.role = user.getRole();
            this.emailVerified = user.getEmailVerified();
            this.isActive = user.getIsActive();
            this.profileImageUrl = user.getProfileImageUrl();
            this.createdAt = user.getCreatedAt();
            this.updatedAt = user.getUpdatedAt();

            // Set role-specific fields
            if (user instanceof Farmer) {
                Farmer farmer = (Farmer) user;
                this.farmName = farmer.getFarmName();
                this.farmAddress = farmer.getFarmAddress();
                this.farmSize = farmer.getFarmSize();
                this.farmingExperience = farmer.getFarmingExperience();
                this.organicCertified = farmer.getOrganicCertified();
                this.verified = farmer.getVerified();
            } else if (user instanceof Buyer) {
                Buyer buyer = (Buyer) user;
                this.loyaltyPoints = buyer.getLoyaltyPoints();
            }
        }
    }

    // All getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }

    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Farmer-specific getters/setters
    public String getFarmName() { return farmName; }
    public void setFarmName(String farmName) { this.farmName = farmName; }

    public String getFarmAddress() { return farmAddress; }
    public void setFarmAddress(String farmAddress) { this.farmAddress = farmAddress; }

    public BigDecimal getFarmSize() { return farmSize; }
    public void setFarmSize(BigDecimal farmSize) { this.farmSize = farmSize; }

    public Integer getFarmingExperience() { return farmingExperience; }
    public void setFarmingExperience(Integer farmingExperience) { this.farmingExperience = farmingExperience; }

    public Boolean getOrganicCertified() { return organicCertified; }
    public void setOrganicCertified(Boolean organicCertified) { this.organicCertified = organicCertified; }

    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }

    // Buyer-specific getters/setters
    public Integer getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(Integer loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
}
