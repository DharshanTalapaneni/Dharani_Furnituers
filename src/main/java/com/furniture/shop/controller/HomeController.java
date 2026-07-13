package com.furniture.shop.controller;

import com.furniture.shop.model.Category;
import com.furniture.shop.model.Product;
import com.furniture.shop.service.CategoryService;
import com.furniture.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model) {
        // Get featured products (limit to 8 for homepage)
        List<Product> featuredProducts = productService.getFeaturedProducts();

        // If no featured products, get the latest products instead
        if (featuredProducts.isEmpty()) {
            List<Product> allProducts = productService.getAllProducts();
            if (allProducts.size() > 8) {
                featuredProducts = allProducts.subList(0, 8);
            } else {
                featuredProducts = allProducts;
            }
        } else if (featuredProducts.size() > 8) {
            featuredProducts = featuredProducts.subList(0, 8);
        }

        // Get active categories
        List<Category> categories = categoryService.getActiveCategories();

        model.addAttribute("featuredProducts", featuredProducts);
        model.addAttribute("categories", categories);
        model.addAttribute("title", "Home - DHARANI FURNITURE");

        return "index";
    }
}