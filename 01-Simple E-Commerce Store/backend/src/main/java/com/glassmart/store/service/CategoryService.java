package com.glassmart.store.service;

import org.springframework.stereotype.Service;
import java.util.List;
@Service public class CategoryService {
    public List<String> all(){return List.of("All Categories","Mobiles","Laptops","Audio","Wearables","Home & Kitchen","Fashion","Beauty","Sports","Books","More");}
    public List<String> featured(){return List.of("Mobiles","Laptops","Audio","Fashion","Home & Kitchen");}
}
