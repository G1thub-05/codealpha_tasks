package com.glassmart.store.controller;

import com.glassmart.store.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categories;
    public CategoryController(CategoryService categories){this.categories=categories;}
    @GetMapping public java.util.List<String> all(){return categories.all();}
    @GetMapping("/featured") public java.util.List<String> featured(){return categories.featured();}
}
