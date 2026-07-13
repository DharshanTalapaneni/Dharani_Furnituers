package com.furniture.shop.repository;

import com.furniture.shop.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    // Find products by category
    List<Product> findByCategory(String category);

    // CHANGED: From findByIsFeaturedTrue() to findByFeaturedTrue()
    List<Product> findByFeaturedTrue();

    // CHANGED: From findByIsNewTrue() to findByNewProductTrue()
    List<Product> findByNewProductTrue();

    // Find products in stock
    List<Product> findByInStockTrue();

    // Search products by name (case insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Search products by name OR description (case insensitive)
    List<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);

    // Alternative: Custom query for search
    @Query("{'$or': [{'name': {$regex: ?0, $options: 'i'}}, {'description': {$regex: ?0, $options: 'i'}}]}")
    List<String> searchByKeyword(String keyword);

    // Find by category and in stock
    List<Product> findByCategoryAndInStockTrue(String category);

    // Find products by price range
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);
}