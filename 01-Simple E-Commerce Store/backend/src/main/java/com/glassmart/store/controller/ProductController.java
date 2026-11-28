package com.glassmart.store.controller;
import com.glassmart.store.model.Product;
import com.glassmart.store.service.ProductService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/products") public class ProductController {
    private final ProductService products;
    public ProductController(ProductService products){this.products=products;}
    @GetMapping public List<Product> all(@RequestParam(name="category", required=false) String category){return products.all(category);}
    @GetMapping("/{id}") public Product one(@PathVariable("id") Long id){return products.byId(id);}
}
