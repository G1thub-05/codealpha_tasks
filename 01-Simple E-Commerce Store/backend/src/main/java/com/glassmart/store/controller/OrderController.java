package com.glassmart.store.controller;
import com.glassmart.store.model.StoreOrder;
import com.glassmart.store.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/orders") public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders){this.orders=orders;}
    private String signedInEmail(HttpSession session){Object email=session.getAttribute("email");if(email==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in to continue.");return email.toString();}
    @PostMapping public StoreOrder place(@RequestBody OrderService.Checkout checkout,HttpSession session){return orders.place(signedInEmail(session),checkout);}
    @GetMapping public List<StoreOrder> mine(HttpSession session){return orders.mine(signedInEmail(session));}
}
