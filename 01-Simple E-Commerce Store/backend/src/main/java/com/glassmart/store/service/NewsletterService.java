package com.glassmart.store.service;

import com.glassmart.store.model.NewsletterSubscriber;
import com.glassmart.store.repository.NewsletterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service public class NewsletterService {
    private final NewsletterRepository subscribers;
    public NewsletterService(NewsletterRepository subscribers){this.subscribers=subscribers;}
    public NewsletterSubscriber subscribe(String email){
        if(email==null||!email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid email address.");
        String normalized=email.trim().toLowerCase();
        if(subscribers.existsByEmailIgnoreCase(normalized))throw new ResponseStatusException(HttpStatus.CONFLICT,"This email is already subscribed.");
        return subscribers.save(new NewsletterSubscriber(normalized));
    }
}
