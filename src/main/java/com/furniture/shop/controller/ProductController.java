package com.furniture.shop.controller;

import com.furniture.shop.model.Category;
import com.furniture.shop.model.Product;
import com.furniture.shop.service.CategoryService;
import com.furniture.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Show all products with optional category filter and search
     */
    @GetMapping
    public String showProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            Model model) {

        List<Product> products;

        if (search != null && !search.trim().isEmpty()) {
            products = productService.searchProducts(search);
            model.addAttribute("searchQuery", search);
        } else if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
            model.addAttribute("selectedCategory", category);
        } else {
            products = productService.getAllProducts();
        }

        // Get dynamic categories for sidebar
        List<Category> categories = categoryService.getActiveCategories();

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("title", "Products - DHARANI FURNITURE");

        return "products";
    }

    /**
     * Show single product detail page
     */
    @GetMapping("/{id}")
    public String showProductDetail(@PathVariable String id, Model model) {
        Product product = productService.getProductById(id).orElse(null);

        if (product == null) {
            return "redirect:/products";
        }

        // Get related products from same category
        List<Product> relatedProducts = productService.getProductsByCategory(product.getCategory());
        relatedProducts.removeIf(p -> p.getId().equals(id)); // Remove current product

        // Limit to 4 related products
        if (relatedProducts.size() > 4) {
            relatedProducts = relatedProducts.subList(0, 4);
        }

        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", relatedProducts);
        model.addAttribute("title", product.getName() + " - DHARANI FURNITURE");

        return "product-detail";
    }

    /**
     * Search products (alternative endpoint for search form)
     */
    @GetMapping("/search")
    public String searchProducts(@RequestParam String query, Model model) {
        List<Product> products = productService.searchProducts(query);
        List<Category> categories = categoryService.getActiveCategories();

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("searchQuery", query);
        model.addAttribute("title", "Search Results - DHARANI FURNITURE");

        return "products";
    }

    /**
     * Filter by category (alternative URL pattern)
     */
    @GetMapping("/category/{category}")
    public String filterByCategory(@PathVariable String category, Model model) {
        List<Product> products = productService.getProductsByCategory(category);
        List<Category> categories = categoryService.getActiveCategories();

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("title", category.substring(0, 1).toUpperCase() + category.substring(1) + " - DHARANI FURNITURE");

        return "products";
    }
}