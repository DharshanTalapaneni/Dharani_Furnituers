package com.furniture.shop.config;

import com.furniture.shop.model.Category;
import com.furniture.shop.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private CategoryService categoryService;

    /**
     * Add categories to all views automatically
     * This makes categories available in the header dropdown on every page
     */
    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        try {
            List<Category> categories = categoryService.getActiveCategories();
            model.addAttribute("categories", categories);
            System.out.println("Categories loaded globally: " + categories.size());
        } catch (Exception e) {
            System.err.println("Error loading categories: " + e.getMessage());
            model.addAttribute("categories", List.of());
        }
    }
}