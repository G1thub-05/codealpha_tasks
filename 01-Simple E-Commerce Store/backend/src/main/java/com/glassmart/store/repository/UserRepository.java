package com.glassmart.store.repository;
import com.glassmart.store.model.StoreUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<StoreUser,Long> { Optional<StoreUser> findByEmailIgnoreCase(String email); }
