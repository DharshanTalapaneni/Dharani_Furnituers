package com.furniture.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("title", "Contact Us - Furniture Shop");
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContactForm(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) boolean newsletter,
            RedirectAttributes redirectAttributes) {

        // Here you would normally save the contact form data to database
        // For now, just show a success message

        System.out.println("Contact Form Submitted:");
        System.out.println("Name: " + firstName + " " + lastName);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
        System.out.println("Subject: " + subject);
        System.out.println("Message: " + message);
        System.out.println("Newsletter: " + newsletter);

        redirectAttributes.addFlashAttribute("success",
                "Thank you, " + firstName + "! Your message has been sent successfully. We'll get back to you soon.");

        return "redirect:/contact";
    }
}