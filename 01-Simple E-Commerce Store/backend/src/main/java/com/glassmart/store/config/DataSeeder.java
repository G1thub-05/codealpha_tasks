package com.glassmart.store.config;

import com.glassmart.store.model.Product;
import com.glassmart.store.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration public class DataSeeder {
    @Bean CommandLineRunner seedProducts(ProductRepository repository){return args->{
        List<Product> samples=List.of(
            new Product("Wireless Earbuds","Pocket-sized sound with a clear, balanced profile and all-day comfort.","Audio",2999,4999,4.8,2100,"https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?auto=format&fit=crop&w=1000&q=85","40% OFF"),
            new Product("Smart Watch","A clean, lightweight companion for movement, sleep and everything between.","Wearables",4999,7999,4.7,1500,"https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=1000&q=85","38% OFF"),
            new Product("Running Sneakers","Cushioned everyday trainers built for early starts and extra miles.","Sports",2499,3999,4.6,3200,"https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=1000&q=85","37% OFF"),
            new Product("Laptop Backpack","A water-resistant carry-all with a padded sleeve and space for daily essentials.","Fashion",1799,2999,4.6,980,"https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=1000&q=85","40% OFF"),
            new Product("Everyday Smartphone","A vivid edge-to-edge display and a camera made for everyday moments.","Mobiles",24999,38999,4.7,4500,"https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=1000&q=85","35% OFF"),
            new Product("Slim Ultrabook","A bright, high-resolution screen in a lightweight aluminum design.","Laptops",64999,79999,4.8,1200,"https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=1000&q=85","19% OFF"),
            new Product("Ceramic Pour-over Set","A slow-morning coffee set with a hand-finished dripper and matching carafe.","Home & Kitchen",1699,2499,4.9,840,"https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=1000&q=85","32% OFF"),
            new Product("Daily Glow Set","A gentle, travel-friendly skincare ritual with three everyday essentials.","Beauty",1299,1999,4.7,1800,"https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?auto=format&fit=crop&w=1000&q=85","35% OFF"),
            new Product("Studio Crossbody","A compact adjustable bag with thoughtful pockets for everyday carry.","Fashion",1499,2499,4.5,760,"https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=1000&q=85","40% OFF"),
            new Product("Portable Bluetooth Speaker","Room-filling sound in a compact wireless speaker with an easy-grip finish.","Audio",3999,5999,4.6,920,"https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=1000&q=85","33% OFF"),
            new Product("The Art of Everyday","A beautifully illustrated book of ideas for creative, everyday living.","Books",899,1299,4.8,430,"https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=1000&q=85","30% OFF")
        );
        for(Product product:samples){
            Product stored=repository.findByNameIgnoreCase(product.getName()).orElse(null);
            if(stored==null) repository.save(product);
            else if(stored.getCompareAtPrice()==0||stored.getReviewCount()==0){stored.setCompareAtPrice(product.getCompareAtPrice());stored.setReviewCount(product.getReviewCount());repository.save(stored);}
        }
    };}
}
