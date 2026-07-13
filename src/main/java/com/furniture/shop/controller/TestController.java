package com.furniture.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;

@Controller
public class TestController {

    @GetMapping("/test-resources")
    @ResponseBody
    public String testResources() {
        StringBuilder result = new StringBuilder();
        result.append("<h2>Resource Test</h2>");

        // Check if files exist
        String uploadDir = "src/main/resources/static/uploads/products/";
        File dir = new File(uploadDir);

        result.append("<p><b>Upload directory exists:</b> ").append(dir.exists()).append("</p>");
        result.append("<p><b>Upload directory path:</b> ").append(dir.getAbsolutePath()).append("</p>");

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            result.append("<p><b>Files in directory:</b></p><ul>");
            if (files != null) {
                for (File file : files) {
                    result.append("<li>").append(file.getName());
                    result.append(" - <a href='/uploads/products/").append(file.getName()).append("' target='_blank'>Test Link</a>");
                    result.append("</li>");
                }
            }
            result.append("</ul>");
        }

        result.append("<h3>Test These Links:</h3>");
        result.append("<ul>");
        result.append("<li><a href='/images/logo.jpg' target='_blank'>Logo (should work)</a></li>");
        result.append("<li><a href='/uploads/products/94658e2b-e491-4dfb-9acd-f59948da86ed.jpg' target='_blank'>Product Image</a></li>");
        result.append("</ul>");

        return result.toString();
    }
}