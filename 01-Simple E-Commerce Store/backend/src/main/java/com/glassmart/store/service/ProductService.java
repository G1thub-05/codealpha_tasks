package com.glassmart.store.service;
import com.glassmart.store.model.Product;
import com.glassmart.store.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Arrays;
@Service public class ProductService {
    public static final List<String> SHOP_CATEGORIES = Arrays.asList("Mobiles","Laptops","Audio","Wearables","Home & Kitchen","Fashion","Beauty","Sports","Books","More");
    private final ProductRepository products;
    public ProductService(ProductRepository products){this.products=products;}
    public List<Product> all(String category){return category==null||category.isBlank()||category.equalsIgnoreCase("All")||category.equalsIgnoreCase("All Categories")?products.findByCategoryInOrderByIdAsc(SHOP_CATEGORIES):products.findByCategoryIgnoreCaseOrderByIdAsc(category);}
    public Product byId(Long id){return products.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Product not found."));}
}
