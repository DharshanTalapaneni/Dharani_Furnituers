package com.furniture.shop.controller;

import com.furniture.shop.model.Category;
import com.furniture.shop.model.Product;
import com.furniture.shop.service.CategoryService;
import com.furniture.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    // ========== DASHBOARD ==========

    @GetMapping
    public String adminDashboard(Model model) {
        List<Product> products = productService.getAllProducts();

        // Calculate statistics
        long totalProducts = products.size();
        long totalCategories = categoryService.countCategories();

        // Count featured products - FIXED
        long featuredCount = products.stream()
                .filter(Product::isFeatured)
                .count();

        // Count new products - FIXED
        long newCount = products.stream()
                .filter(Product::isNew)
                .count();

        model.addAttribute("products", products);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("featuredCount", featuredCount);
        model.addAttribute("newCount", newCount);
        model.addAttribute("title", "Admin Dashboard - DHARANI FURNITURE");

        return "admin/dashboard";
    }

    // ========== PRODUCT MANAGEMENT ==========

    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("title", "Manage Products - DHARANI FURNITURE Admin");
        return "admin/products-list";
    }

    @GetMapping("/products/add")
    public String showAddProductForm(Model model) {
        Product product = new Product();
        // Set default values
        product.setInStock(true);
        product.setFeatured(false);
        product.setNew(false);

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("title", "Add New Product - DHARANI FURNITURE Admin");
        return "admin/product-form";
    }

    @PostMapping("/products/add")
    public String addProduct(
            @ModelAttribute Product product,
            @RequestParam(value = "mainImageFile", required = false) MultipartFile mainImageFile,
            RedirectAttributes redirectAttributes) {

        try {
            System.out.println("=== DEBUG: Adding Product ===");
            System.out.println("Product Name: " + product.getName());
            System.out.println("Is Featured: " + product.isFeatured());
            System.out.println("Is New: " + product.isNew());
            System.out.println("In Stock: " + product.isInStock());

            // Save only main image
            if (mainImageFile != null && !mainImageFile.isEmpty()) {
                String mainImagePath = productService.saveImage(mainImageFile);
                product.setMainImage(mainImagePath);
            }

            Product savedProduct = productService.saveProduct(product);
            System.out.println("Saved product ID: " + savedProduct.getId());
            System.out.println("=== DEBUG: End ===");

            redirectAttributes.addFlashAttribute("success", "Product added successfully!");
            return "redirect:/admin/products";

        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error uploading image: " + e.getMessage());
            return "redirect:/admin/products/add";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error adding product: " + e.getMessage());
            return "redirect:/admin/products/add";
        }
    }

    @GetMapping("/products/edit/{id}")
    public String showEditProductForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(id).orElse(null);

        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "Product not found!");
            return "redirect:/admin/products";
        }

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("title", "Edit Product - DHARANI FURNITURE Admin");
        return "admin/product-form";
    }

    @PostMapping("/products/edit/{id}")
    public String updateProduct(
            @PathVariable String id,
            @ModelAttribute Product product,
            @RequestParam(value = "mainImageFile", required = false) MultipartFile mainImageFile,
            RedirectAttributes redirectAttributes) {

        try {
            Product existingProduct = productService.getProductById(id).orElse(null);
            if (existingProduct == null) {
                redirectAttributes.addFlashAttribute("error", "Product not found!");
                return "redirect:/admin/products";
            }

            product.setId(id);
            product.setCreatedAt(existingProduct.getCreatedAt());

            // Update main image if new one is uploaded
            if (mainImageFile != null && !mainImageFile.isEmpty()) {
                String mainImagePath = productService.saveImage(mainImageFile);
                product.setMainImage(mainImagePath);
            } else {
                product.setMainImage(existingProduct.getMainImage());
            }

            // Keep existing additional images
            product.setAdditionalImages(existingProduct.getAdditionalImages());

            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
            return "redirect:/admin/products";

        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error uploading image: " + e.getMessage());
            return "redirect:/admin/products/edit/" + id;
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error updating product: " + e.getMessage());
            return "redirect:/admin/products/edit/" + id;
        }
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error deleting product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    // ========== CATEGORY MANAGEMENT ==========

    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Manage Categories - DHARANI FURNITURE Admin");
        return "admin/categories-list";
    }

    @GetMapping("/categories/add")
    public String showAddCategoryForm(Model model) {
        Category category = new Category();
        category.setActive(true); // Default to active

        model.addAttribute("category", category);
        model.addAttribute("title", "Add New Category - DHARANI FURNITURE Admin");
        return "admin/category-form";
    }

    @PostMapping("/categories/add")
    public String addCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        try {
            // Check if category name already exists
            if (categoryService.existsByName(category.getName())) {
                redirectAttributes.addFlashAttribute("error", "Category with this name already exists!");
                return "redirect:/admin/categories/add";
            }

            // Set default values if not provided
            if (category.getIcon() == null || category.getIcon().isEmpty()) {
                category.setIcon("fas fa-box");
            }

            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("success", "Category added successfully!");
            return "redirect:/admin/categories";

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error adding category: " + e.getMessage());
            return "redirect:/admin/categories/add";
        }
    }

    @GetMapping("/categories/edit/{id}")
    public String showEditCategoryForm(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.getCategoryById(id).orElse(null);

        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Category not found!");
            return "redirect:/admin/categories";
        }

        model.addAttribute("category", category);
        model.addAttribute("title", "Edit Category - DHARANI FURNITURE Admin");
        return "admin/category-form";
    }

    @PostMapping("/categories/edit/{id}")
    public String updateCategory(@PathVariable String id, @ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        try {
            Category existingCategory = categoryService.getCategoryById(id).orElse(null);
            if (existingCategory == null) {
                redirectAttributes.addFlashAttribute("error", "Category not found!");
                return "redirect:/admin/categories";
            }

            category.setId(id);
            category.setCreatedAt(existingCategory.getCreatedAt());

            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("success", "Category updated successfully!");
            return "redirect:/admin/categories";

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error updating category: " + e.getMessage());
            return "redirect:/admin/categories/edit/" + id;
        }
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Category deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error deleting category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}