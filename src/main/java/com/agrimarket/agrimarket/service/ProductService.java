package com.agrimarket.agrimarket.service;


import com.agrimarket.agrimarket.dto.ProductDTO;
import com.agrimarket.agrimarket.entity.Category;
import com.agrimarket.agrimarket.entity.Farmer;
import com.agrimarket.agrimarket.entity.Product;
import com.agrimarket.agrimarket.entity.ProductImage;
import com.agrimarket.agrimarket.repository.CategoryRepository;
import com.agrimarket.agrimarket.repository.FarmerRepository;
import com.agrimarket.agrimarket.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FileStorageService fileStorageService;

    // Get all products (with option to exclude current user's products)
    public Page<Product> getAllProducts(Pageable pageable, Long excludeFarmerId) {
        if (excludeFarmerId != null) {
            return productRepository.findByStatusAndFarmerIdNot(
                    Product.ProductStatus.AVAILABLE, excludeFarmerId, pageable);
        }
        return productRepository.findByStatus(Product.ProductStatus.AVAILABLE, pageable);
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return getAllProducts(pageable, null);
    }

    // Get products by category (with option to exclude current user's products)
    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable, Long excludeFarmerId) {
        if (excludeFarmerId != null) {
            return productRepository.findByCategoryIdAndStatusAndFarmerIdNot(
                    categoryId, Product.ProductStatus.AVAILABLE, excludeFarmerId, pageable);
        }
        return productRepository.findByCategoryIdAndStatus(categoryId, Product.ProductStatus.AVAILABLE, pageable);
    }

    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        return getProductsByCategory(categoryId, pageable, null);
    }

    // Search products (with option to exclude current user's products)
    public Page<Product> searchProducts(String keyword, Pageable pageable, Long excludeFarmerId) {
        if (excludeFarmerId != null) {
            return productRepository.findByStatusAndNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndFarmerIdNot(
                    Product.ProductStatus.AVAILABLE, keyword, excludeFarmerId, pageable);
        }
        return productRepository.findByStatusAndNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                Product.ProductStatus.AVAILABLE, keyword, pageable);
    }

    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return searchProducts(keyword, pageable, null);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByStatusAndFeaturedOrderByCreatedAtDesc(
                Product.ProductStatus.AVAILABLE, true);
    }

    public List<Product> getSimilarProducts(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        return productRepository.findSimilarProducts(product.getCategory().getId(), productId);
    }

    public Page<Product> getFarmerProducts(Long farmerId, Pageable pageable) {
        return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId, pageable);
    }

    public Product createProduct(ProductDTO productDTO, Long farmerId, List<MultipartFile> images) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        product.setUnit(productDTO.getUnit());
        product.setMinimumOrder(productDTO.getMinimumOrder());
        product.setHarvestDate(productDTO.getHarvestDate());
        product.setExpiryDate(productDTO.getExpiryDate());
        product.setOrganic(productDTO.getOrganic() != null ? productDTO.getOrganic() : false);
        product.setSeasonal(productDTO.getSeasonal() != null ? productDTO.getSeasonal() : true);
        product.setFarmingMethod(productDTO.getFarmingMethod());
        product.setStorageInstructions(productDTO.getStorageInstructions());
        product.setOriginLocation(productDTO.getOriginLocation());
        product.setFarmer(farmer);
        product.setCategory(category);

        product = productRepository.save(product);

        // Handle image uploads
        if (images != null && !images.isEmpty()) {
            for (int i = 0; i < images.size(); i++) {
                MultipartFile image = images.get(i);
                try {
                    String imageUrl = fileStorageService.storeFile(image);
                    ProductImage productImage = new ProductImage(product, imageUrl, product.getName());
                    productImage.setIsPrimary(i == 0);
                    productImage.setDisplayOrder(i);
                    product.getImages().add(productImage);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to store image file", e);
                }
            }
            product = productRepository.save(product);
        }

        return product;
    }

    public Product updateProduct(Long id, ProductDTO productDTO, Long farmerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new RuntimeException("Not authorized to update this product");
        }

        if (productDTO.getName() != null) {
            product.setName(productDTO.getName());
        }
        if (productDTO.getDescription() != null) {
            product.setDescription(productDTO.getDescription());
        }
        if (productDTO.getPrice() != null) {
            product.setPrice(productDTO.getPrice());
        }
        if (productDTO.getQuantity() != null) {
            product.setQuantity(productDTO.getQuantity());
        }
        if (productDTO.getUnit() != null) {
            product.setUnit(productDTO.getUnit());
        }
        if (productDTO.getMinimumOrder() != null) {
            product.setMinimumOrder(productDTO.getMinimumOrder());
        }
        if (productDTO.getHarvestDate() != null) {
            product.setHarvestDate(productDTO.getHarvestDate());
        }
        if (productDTO.getExpiryDate() != null) {
            product.setExpiryDate(productDTO.getExpiryDate());
        }
        if (productDTO.getOrganic() != null) {
            product.setOrganic(productDTO.getOrganic());
        }
        if (productDTO.getSeasonal() != null) {
            product.setSeasonal(productDTO.getSeasonal());
        }
        if (productDTO.getFarmingMethod() != null) {
            product.setFarmingMethod(productDTO.getFarmingMethod());
        }
        if (productDTO.getStorageInstructions() != null) {
            product.setStorageInstructions(productDTO.getStorageInstructions());
        }
        if (productDTO.getOriginLocation() != null) {
            product.setOriginLocation(productDTO.getOriginLocation());
        }

        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDTO.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        return productRepository.save(product);
    }

    public void deleteProduct(Long id, Long farmerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new RuntimeException("Not authorized to delete this product");
        }

        productRepository.delete(product);
    }

    public Product updateProductStatus(Long id, Product.ProductStatus status, Long farmerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new RuntimeException("Not authorized to update this product");
        }

        product.setStatus(status);
        return productRepository.save(product);
    }
}
