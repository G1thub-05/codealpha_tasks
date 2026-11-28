package com.glassmart.store.controller;

import com.glassmart.store.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviews;
    public ReviewController(ReviewService reviews){this.reviews=reviews;}
    @GetMapping("/featured") public java.util.List<ReviewService.Review> featured(){return reviews.featured();}
}
