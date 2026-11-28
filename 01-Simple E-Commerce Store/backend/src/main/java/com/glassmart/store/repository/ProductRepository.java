package com.glassmart.store.repository;
import com.glassmart.store.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductRepository extends JpaRepository<Product,Long> { List<Product> findAllByOrderByIdAsc(); List<Product> findByCategoryIgnoreCaseOrderByIdAsc(String category); List<Product> findByCategoryInOrderByIdAsc(List<String> categories); boolean existsByNameIgnoreCase(String name); java.util.Optional<Product> findByNameIgnoreCase(String name); }
