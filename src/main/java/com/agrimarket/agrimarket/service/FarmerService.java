package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.dto.UserDTO;
import com.agrimarket.agrimarket.entity.Farmer;
import com.agrimarket.agrimarket.entity.Order;
import com.agrimarket.agrimarket.entity.OrderItem;
import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.repository.FarmerRepository;
import com.agrimarket.agrimarket.repository.OrderRepository;
import com.agrimarket.agrimarket.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class FarmerService {

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    // MISSING METHOD - ADD THIS
    public Page<Order> getFarmerOrders(Long farmerId, Pageable pageable) {
        return orderRepository.findOrdersByFarmerId(farmerId, pageable);
    }

    // ALTERNATIVE METHOD - List version
    public List<Order> getFarmerOrdersList(Long farmerId) {
        return orderRepository.findOrdersByFarmerId(farmerId);
    }

    public Farmer getFarmerById(Long farmerId) {
        return farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
    }

    public UserDTO updateFarmerProfile(Long farmerId, Map<String, Object> updates) {
        Farmer farmer = getFarmerById(farmerId);

        // Update base user fields
        if (updates.containsKey("firstName")) {
            farmer.setFirstName((String) updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            farmer.setLastName((String) updates.get("lastName"));
        }
        if (updates.containsKey("phoneNumber")) {
            farmer.setPhoneNumber((String) updates.get("phoneNumber"));
        }
        if (updates.containsKey("profileImageUrl")) {
            farmer.setProfileImageUrl((String) updates.get("profileImageUrl"));
        }

        // Update farmer-specific fields
        if (updates.containsKey("farmName")) {
            farmer.setFarmName((String) updates.get("farmName"));
        }
        if (updates.containsKey("farmAddress")) {
            farmer.setFarmAddress((String) updates.get("farmAddress"));
        }
        if (updates.containsKey("farmSize")) {
            farmer.setFarmSize((BigDecimal) updates.get("farmSize"));
        }
        if (updates.containsKey("farmingExperience")) {
            farmer.setFarmingExperience((Integer) updates.get("farmingExperience"));
        }
        if (updates.containsKey("organicCertified")) {
            farmer.setOrganicCertified((Boolean) updates.get("organicCertified"));
        }
        if (updates.containsKey("farmLatitude")) {
            farmer.setFarmLatitude((BigDecimal) updates.get("farmLatitude"));
        }
        if (updates.containsKey("farmLongitude")) {
            farmer.setFarmLongitude((BigDecimal) updates.get("farmLongitude"));
        }
        if (updates.containsKey("farmDescription")) {
            farmer.setFarmDescription((String) updates.get("farmDescription"));
        }

        farmer = farmerRepository.save(farmer);
        return new UserDTO(farmer);
    }

    public Map<String, Object> getFarmerDashboard(Long farmerId) {
        Farmer farmer = getFarmerById(farmerId);
        Map<String, Object> dashboard = new HashMap<>();

        try {
            // Product statistics
            List<Product> allProducts = productRepository.findByFarmerId(farmerId);

            long totalProducts = allProducts.size();
            long availableProducts = allProducts.stream()
                    .filter(p -> p.getStatus() == Product.ProductStatus.AVAILABLE)
                    .count();
            long outOfStockProducts = allProducts.stream()
                    .filter(p -> p.getStatus() == Product.ProductStatus.OUT_OF_STOCK)
                    .count();

            dashboard.put("totalProducts", totalProducts);
            dashboard.put("availableProducts", availableProducts);
            dashboard.put("outOfStockProducts", outOfStockProducts);

            // Order statistics using the new method
            Page<Order> farmerOrdersPage = getFarmerOrders(farmerId, PageRequest.of(0, Integer.MAX_VALUE));
            List<Order> farmerOrders = farmerOrdersPage.getContent();

            BigDecimal totalRevenue = farmerOrders.stream()
                    .flatMap(order -> order.getItems().stream())
                    .filter(item -> item.getProduct().getFarmer().getId().equals(farmerId))
                    .map(OrderItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            dashboard.put("totalOrders", farmerOrders.size());
            dashboard.put("totalRevenue", totalRevenue);

            BigDecimal averageOrderValue = farmerOrders.size() > 0 ?
                    totalRevenue.divide(BigDecimal.valueOf(farmerOrders.size()), 2, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
            dashboard.put("averageOrderValue", averageOrderValue);

            // Pending orders count
            long pendingOrders = farmerOrders.stream()
                    .filter(order -> order.getStatus() == Order.OrderStatus.PENDING)
                    .count();
            dashboard.put("pendingOrders", pendingOrders);

            // Recent orders
            List<Order> recentOrders = farmerOrders.stream()
                    .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                    .limit(5)
                    .toList();
            dashboard.put("recentOrders", recentOrders);

            // Monthly revenue (last 6 months)
            Map<String, BigDecimal> monthlyRevenue = getMonthlyRevenue(farmerId, 6);
            dashboard.put("monthlyRevenue", monthlyRevenue);

            // Top selling products
            List<Product> topProducts = getTopSellingProducts(farmerId, 5);
            dashboard.put("topProducts", topProducts);

        } catch (Exception e) {
            // Return default values if there's an error
            dashboard.put("totalProducts", 0L);
            dashboard.put("availableProducts", 0L);
            dashboard.put("outOfStockProducts", 0L);
            dashboard.put("totalOrders", 0L);
            dashboard.put("totalRevenue", BigDecimal.ZERO);
            dashboard.put("pendingOrders", 0L);
            dashboard.put("averageOrderValue", BigDecimal.ZERO);
            dashboard.put("recentOrders", List.of());
            dashboard.put("monthlyRevenue", Map.of());
            dashboard.put("topProducts", List.of());
            dashboard.put("error", e.getMessage());
        }

        return dashboard;
    }

    public Map<String, BigDecimal> getMonthlyRevenue(Long farmerId, int months) {
        Map<String, BigDecimal> monthlyRevenue = new HashMap<>();
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minus(months, ChronoUnit.MONTHS);

        try {
            List<Order> orders = orderRepository.findByCreatedAtBetween(startDate, endDate);

            // Group by month and calculate revenue
            orders.forEach(order -> {
                String monthKey = order.getCreatedAt().getMonth().toString() + " " +
                        order.getCreatedAt().getYear();

                BigDecimal farmerRevenue = order.getItems().stream()
                        .filter(item -> item.getProduct().getFarmer().getId().equals(farmerId))
                        .map(OrderItem::getTotalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                monthlyRevenue.merge(monthKey, farmerRevenue, BigDecimal::add);
            });
        } catch (Exception e) {
            // Return empty map if there's an error
        }

        return monthlyRevenue;
    }

    public List<Product> getTopSellingProducts(Long farmerId, int limit) {
        try {
            Pageable pageable = PageRequest.of(0, limit);
            return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId, pageable)
                    .getContent();
        } catch (Exception e) {
            return List.of();
        }
    }

    public List<Farmer> getNearbyFarmers(BigDecimal latitude, BigDecimal longitude, Double radiusKm) {
        try {
            // For now, return all farmers - implement geospatial query later
            return farmerRepository.findAll().stream().limit(10).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    public Page<Product> getFarmerProducts(Long farmerId, Pageable pageable) {
        return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId, pageable);
    }

    public Map<String, Object> getFarmerAnalytics(Long farmerId) {
        Map<String, Object> analytics = new HashMap<>();

        try {
            // Product performance
            List<Product> products = productRepository.findByFarmerId(farmerId);

            analytics.put("totalProducts", products.size());
            analytics.put("organicProducts", products.stream()
                    .filter(Product::getOrganic).count());
            analytics.put("seasonalProducts", products.stream()
                    .filter(Product::getSeasonal).count());

            // Revenue analytics using the new method
            Map<String, BigDecimal> revenueData = getMonthlyRevenue(farmerId, 12);
            analytics.put("yearlyRevenue", revenueData);

            // Order status distribution
            List<Order> orders = getFarmerOrdersList(farmerId);

            Map<String, Long> statusDistribution = new HashMap<>();
            for (Order order : orders) {
                statusDistribution.merge(order.getStatus().toString(), 1L, Long::sum);
            }
            analytics.put("orderStatusDistribution", statusDistribution);

        } catch (Exception e) {
            // Return default analytics
            analytics.put("totalProducts", 0);
            analytics.put("organicProducts", 0L);
            analytics.put("seasonalProducts", 0L);
            analytics.put("yearlyRevenue", Map.of());
            analytics.put("orderStatusDistribution", Map.of());
            analytics.put("error", e.getMessage());
        }

        return analytics;
    }

    public boolean verifyFarmer(Long farmerId, Map<String, String> verificationData) {
        try {
            Farmer farmer = getFarmerById(farmerId);

            // In a real implementation, this would involve document verification
            // For now, we'll just mark as verified if required data is provided
            if (verificationData.containsKey("businessLicense") &&
                    verificationData.containsKey("identityProof")) {

                farmer.setVerified(true);
                farmerRepository.save(farmer);
                return true;
            }
        } catch (Exception e) {
            return false;
        }

        return false;
    }

    // ORDER MANAGEMENT METHODS FOR FARMERS
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status, Long farmerId) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Check if farmer has products in this order
            boolean hasProductsInOrder = order.getItems().stream()
                    .anyMatch(item -> item.getProduct().getFarmer().getId().equals(farmerId));

            if (!hasProductsInOrder) {
                throw new RuntimeException("Not authorized to update this order");
            }

            order.setStatus(status);
            return orderRepository.save(order);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update order status: " + e.getMessage());
        }
    }

    public Map<String, Object> getFarmerOrderStatistics(Long farmerId) {
        try {
            List<Order> orders = getFarmerOrdersList(farmerId);
            Map<String, Object> stats = new HashMap<>();

            // Count by status
            Map<String, Long> statusCounts = new HashMap<>();
            BigDecimal totalRevenue = BigDecimal.ZERO;

            for (Order order : orders) {
                statusCounts.merge(order.getStatus().toString(), 1L, Long::sum);

                // Calculate farmer's revenue from this order
                BigDecimal orderRevenue = order.getItems().stream()
                        .filter(item -> item.getProduct().getFarmer().getId().equals(farmerId))
                        .map(OrderItem::getTotalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                totalRevenue = totalRevenue.add(orderRevenue);
            }

            stats.put("totalOrders", orders.size());
            stats.put("totalRevenue", totalRevenue);
            stats.put("statusDistribution", statusCounts);
            stats.put("averageOrderValue", orders.isEmpty() ? BigDecimal.ZERO :
                    totalRevenue.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP));

            return stats;
        } catch (Exception e) {
            return Map.of(
                    "totalOrders", 0,
                    "totalRevenue", BigDecimal.ZERO,
                    "statusDistribution", Map.of(),
                    "averageOrderValue", BigDecimal.ZERO,
                    "error", e.getMessage()
            );
        }
    }
}
