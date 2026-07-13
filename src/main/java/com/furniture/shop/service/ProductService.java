package com.furniture.shop.service;

import com.furniture.shop.model.Product;
import com.furniture.shop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Upload directory - at project root for persistence across rebuilds
    private static final String UPLOAD_DIR = "uploads/products/";

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrue();
    }

    public List<Product> getNewProducts() {
        return productRepository.findByNewProductTrue();
    }

    public List<Product> getInStockProducts() {
        return productRepository.findByInStockTrue();
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    public List<Product> getInStockProductsByCategory(String category) {
        return productRepository.findByCategoryAndInStockTrue(category);
    }

    public List<Product> getProductsByPriceRange(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public Product saveProduct(Product product) {
        if (product.getId() == null) {
            product.setCreatedAt(LocalDateTime.now());
        }
        product.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    public void deleteProduct(String id) {
        // TODO: Also delete associated image files when deleting product
        productRepository.deleteById(id);
    }

    /**
     * Save uploaded image file to uploads directory
     * @param file The uploaded file
     * @return Web-accessible path to the image (e.g., /uploads/products/uuid.jpg)
     * @throws IOException if file cannot be saved
     */
    public String saveImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("Failed to store empty file");
        }

        // Create upload directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (created) {
                System.out.println("✓ Created upload directory: " + uploadDir.getAbsolutePath());
            } else {
                throw new IOException("Failed to create upload directory: " + uploadDir.getAbsolutePath());
            }
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            // Default to .jpg if no extension found
            extension = ".jpg";
        }

        String filename = UUID.randomUUID().toString() + extension;
        Path filePath = Paths.get(UPLOAD_DIR + filename);

        // Save file
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("========================================");
            System.out.println("✓ Image Saved Successfully");
            System.out.println("========================================");
            System.out.println("Original: " + originalFilename);
            System.out.println("Saved as: " + filename);
            System.out.println("File Path: " + filePath.toAbsolutePath());
            System.out.println("Web Path: /uploads/products/" + filename);
            System.out.println("File Size: " + file.getSize() + " bytes");
            System.out.println("========================================");

        } catch (IOException e) {
            System.err.println("✗ Failed to save image: " + e.getMessage());
            throw new IOException("Failed to save image: " + e.getMessage(), e);
        }

        // Return web-accessible path
        return "/uploads/products/" + filename;
    }

    /**
     * Save multiple image files
     * @param files Array of uploaded files
     * @return List of web-accessible paths
     * @throws IOException if any file cannot be saved
     */
    public List<String> saveMultipleImages(MultipartFile[] files) throws IOException {
        List<String> imagePaths = new ArrayList<>();

        if (files != null) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    try {
                        String imagePath = saveImage(file);
                        imagePaths.add(imagePath);
                    } catch (IOException e) {
                        System.err.println("✗ Failed to save image: " + file.getOriginalFilename());
                        // Continue with other images even if one fails
                    }
                }
            }
        }

        return imagePaths;
    }

    public long countProducts() {
        return productRepository.count();
    }

    public long countByCategory(String category) {
        return productRepository.findByCategory(category).size();
    }
}