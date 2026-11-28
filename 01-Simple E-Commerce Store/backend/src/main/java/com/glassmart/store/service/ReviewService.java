package com.glassmart.store.service;

import org.springframework.stereotype.Service;
import java.util.List;
@Service public class ReviewService {
    public record Review(String name,String location,String quote,double rating,String avatarUrl) {}
    public List<Review> featured(){return List.of(
        new Review("Priya Sharma","Mumbai","Great shopping experience! The product quality is excellent and delivery was super fast.",5,"https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=160&h=160&q=80"),
        new Review("Aarav Mehta","Bengaluru","Found exactly what I wanted. The checkout was simple and my order arrived right on time.",5,"https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=160&h=160&q=80"),
        new Review("Ananya Rao","Pune","Lovely range, clear prices and really helpful updates from order to delivery.",5,"https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=160&h=160&q=80")
    );}
}
