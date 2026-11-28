package com.glassmart.store.repository;
import com.glassmart.store.model.NewsletterSubscriber;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NewsletterRepository extends JpaRepository<NewsletterSubscriber,Long> { boolean existsByEmailIgnoreCase(String email); }
