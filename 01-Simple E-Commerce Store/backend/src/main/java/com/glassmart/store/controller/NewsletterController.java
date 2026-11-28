package com.glassmart.store.controller;

import com.glassmart.store.model.NewsletterSubscriber;
import com.glassmart.store.service.NewsletterService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/newsletter")
public class NewsletterController {
    private final NewsletterService newsletter;
    public NewsletterController(NewsletterService newsletter){this.newsletter=newsletter;}
    public record SubscribeRequest(String email) {}
    @PostMapping("/subscribe") public Map<String,Object> subscribe(@RequestBody SubscribeRequest request){
        NewsletterSubscriber subscriber=newsletter.subscribe(request.email());
        return Map.of("message","You're on the list. Watch your inbox for something good.","email",subscriber.getEmail());
    }
}
