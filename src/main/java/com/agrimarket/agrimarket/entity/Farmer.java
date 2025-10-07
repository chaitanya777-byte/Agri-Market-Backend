package com.agrimarket.agrimarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "farmers")
public class Farmer extends User {

    @Column(name = "farm_name", nullable = false)
    private String farmName;

    @Column(name = "farm_address", nullable = false, columnDefinition = "TEXT")
    private String farmAddress;

    @Column(name = "farm_size", precision = 10, scale = 2)
    private BigDecimal farmSize;

    @Column(name = "farming_experience")
    private Integer farmingExperience;

    @Column(name = "organic_certified")
    private Boolean organicCertified = false;

    @Column(name = "farm_latitude", precision = 10, scale = 8)
    private BigDecimal farmLatitude;

    @Column(name = "farm_longitude", precision = 11, scale = 8)
    private BigDecimal farmLongitude;

    @Column(name = "farm_description", columnDefinition = "TEXT")
    private String farmDescription;

    @Column(name = "certification_number")
    private String certificationNumber;

    @Column(name = "verified")
    private Boolean verified = false;

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Product> products = new ArrayList<>();

    // Constructors
    public Farmer() {
        super();
        setRole(Role.FARMER);
    }

    public Farmer(String email, String password, String firstName, String lastName,
                  String phoneNumber, String farmName, String farmAddress) {
        super(email, password, firstName, lastName, phoneNumber, Role.FARMER);
        this.farmName = farmName;
        this.farmAddress = farmAddress;
    }

    // Getters and Setters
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

    public BigDecimal getFarmLatitude() { return farmLatitude; }
    public void setFarmLatitude(BigDecimal farmLatitude) { this.farmLatitude = farmLatitude; }

    public BigDecimal getFarmLongitude() { return farmLongitude; }
    public void setFarmLongitude(BigDecimal farmLongitude) { this.farmLongitude = farmLongitude; }

    public String getFarmDescription() { return farmDescription; }
    public void setFarmDescription(String farmDescription) { this.farmDescription = farmDescription; }

    public String getCertificationNumber() { return certificationNumber; }
    public void setCertificationNumber(String certificationNumber) { this.certificationNumber = certificationNumber; }

    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }

    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }
}
