package com.agrimarket.agrimarket.dto;

import com.agrimarket.agrimarket.entity.Product;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductDTO {
    private Long id;

    @NotBlank(message = "{product.name.required}")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @Size(max = 1000, message = "{product.description.length}")
    private String description;

    @NotNull(message = "{validation.price.required}")
    @DecimalMin(value = "0.01", message = "{validation.price.positive}")
    @DecimalMax(value = "999999.99", message = "{product.price.range}")
    @Digits(integer = 6, fraction = 2, message = "Price format is invalid")
    private BigDecimal price;

    @NotNull(message = "{validation.quantity.required}")
    @DecimalMin(value = "0.01", message = "{validation.quantity.positive}")
    @Digits(integer = 8, fraction = 2, message = "Quantity format is invalid")
    private BigDecimal quantity;

    @NotNull(message = "{validation.unit.required}")
    private Product.Unit unit;

    @DecimalMin(value = "0.01", message = "Minimum order must be greater than 0")
    private BigDecimal minimumOrder;

    @Future(message = "Harvest date must be in the future")
    private LocalDate harvestDate;

    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;

    private Boolean organic = false;
    private Boolean seasonal = true;
    private Product.ProductStatus status = Product.ProductStatus.AVAILABLE;
    private Boolean featured = false;

    @Size(max = 100, message = "Farming method cannot exceed 100 characters")
    private String farmingMethod;

    @Size(max = 500, message = "Storage instructions cannot exceed 500 characters")
    private String storageInstructions;

    @Size(max = 100, message = "Origin location cannot exceed 100 characters")
    private String originLocation;

    @NotNull(message = "{validation.category.required}")
    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    private Long farmerId;

    // Constructors, getters, and setters remain the same...
    public ProductDTO() {}

    public ProductDTO(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.price = product.getPrice();
        this.quantity = product.getQuantity();
        this.unit = product.getUnit();
        this.minimumOrder = product.getMinimumOrder();
        this.harvestDate = product.getHarvestDate();
        this.expiryDate = product.getExpiryDate();
        this.organic = product.getOrganic();
        this.seasonal = product.getSeasonal();
        this.status = product.getStatus();
        this.featured = product.getFeatured();
        this.farmingMethod = product.getFarmingMethod();
        this.storageInstructions = product.getStorageInstructions();
        this.originLocation = product.getOriginLocation();
        this.categoryId = product.getCategory().getId();
        this.farmerId = product.getFarmer().getId();
    }

    // All getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public Product.Unit getUnit() { return unit; }
    public void setUnit(Product.Unit unit) { this.unit = unit; }

    public BigDecimal getMinimumOrder() { return minimumOrder; }
    public void setMinimumOrder(BigDecimal minimumOrder) { this.minimumOrder = minimumOrder; }

    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public Boolean getOrganic() { return organic; }
    public void setOrganic(Boolean organic) { this.organic = organic; }

    public Boolean getSeasonal() { return seasonal; }
    public void setSeasonal(Boolean seasonal) { this.seasonal = seasonal; }

    public Product.ProductStatus getStatus() { return status; }
    public void setStatus(Product.ProductStatus status) { this.status = status; }

    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }

    public String getFarmingMethod() { return farmingMethod; }
    public void setFarmingMethod(String farmingMethod) { this.farmingMethod = farmingMethod; }

    public String getStorageInstructions() { return storageInstructions; }
    public void setStorageInstructions(String storageInstructions) { this.storageInstructions = storageInstructions; }

    public String getOriginLocation() { return originLocation; }
    public void setOriginLocation(String originLocation) { this.originLocation = originLocation; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long farmerId) { this.farmerId = farmerId; }
}
