package com.furniture.shop.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;
    private String category;
    private Double price;
    private String shortDescription;
    private String description;

    // Product details
    private String material;
    private String dimensions;
    private String color;
    private String weight;

    // Images
    private String mainImage;
    private List<String> additionalImages;

    // Status flags - CHANGED: Remove 'is' prefix for cleaner Lombok generation
    private boolean inStock = true;      // Default to true
    private boolean featured = false;    // Changed from isFeatured
    private boolean newProduct = false;  // Changed from isNew

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Custom getters for backward compatibility (if needed)
    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isNew() {
        return newProduct;
    }

    public void setNew(boolean newProduct) {
        this.newProduct = newProduct;
    }
}