package com.furniture.shop.repository;

import com.furniture.shop.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {

    // Find category by name
    Optional<Category> findByName(String name);

    // Find all active categories
    List<Category> findByActiveTrue();

    // Check if category exists by name
    boolean existsByName(String name);
}