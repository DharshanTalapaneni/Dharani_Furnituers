package com.furniture.shop.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "categories")
public class Category {

    @Id
    private String id;

    private String name;        // e.g., "sofas"
    private String displayName; // e.g., "Sofas"
    private String description;
    private String icon;        // FontAwesome icon class, e.g., "fas fa-couch"
    private boolean active;     // Whether category is active/visible

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}