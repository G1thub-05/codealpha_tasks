package com.glassmart.store.service;

import com.glassmart.store.model.*;
import com.glassmart.store.repository.OrderRepository;
import com.glassmart.store.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service public class OrderService {
    private final OrderRepository orders; private final UserRepository users; private final ProductService products; private final ObjectMapper mapper; private final CouponService coupons;
    public OrderService(OrderRepository orders,UserRepository users,ProductService products,ObjectMapper mapper,CouponService coupons){this.orders=orders;this.users=users;this.products=products;this.mapper=mapper;this.coupons=coupons;}
    public record Line(Long productId,int quantity) {}
    public record Checkout(String name,String address,List<Line> items,String couponCode) {}
    @Transactional public StoreOrder place(String email,Checkout request){
        if(request==null||request.name()==null||request.name().isBlank()||request.address()==null||request.address().isBlank()||request.items()==null||request.items().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Add items and complete the shipping details.");
        StoreUser user=users.findByEmailIgnoreCase(email).orElseThrow();
        List<Map<String,Object>> snapshot=new ArrayList<>(); double total=0;
        for(Line line:request.items()){
            if(line.quantity()<1||line.quantity()>99) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be between 1 and 99.");
            Product product=products.byId(line.productId()); total+=product.getPrice()*line.quantity();
            snapshot.add(Map.of("productId",product.getId(),"name",product.getName(),"price",product.getPrice(),"imageUrl",product.getImageUrl(),"quantity",line.quantity()));
        }
        double subtotal=Math.round(total*100.0)/100.0;
        double discount=0; String couponCode=null;
        if(request.couponCode()!=null&&!request.couponCode().isBlank()){
            CouponService.CouponResult result=coupons.validate(request.couponCode(),subtotal);
            if(!result.valid())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,result.message());
            discount=result.discount();couponCode=result.code();
        }
        double shipping=subtotal>=15000?0:99;
        double grandTotal=Math.round((subtotal-discount+shipping)*100.0)/100.0;
        try{return orders.save(new StoreOrder(user,mapper.writeValueAsString(snapshot),subtotal,shipping,discount,couponCode,grandTotal,request.name().trim(),request.address().trim()));}
        catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not save order.");}
    }
    public List<StoreOrder> mine(String email){return users.findByEmailIgnoreCase(email).map(user->orders.findByUserIdOrderByCreatedAtDesc(user.getId())).orElse(List.of());}
}
