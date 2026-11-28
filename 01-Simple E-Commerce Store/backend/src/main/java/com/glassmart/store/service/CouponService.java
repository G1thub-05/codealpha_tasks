package com.glassmart.store.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service public class CouponService {
    public record CouponResult(boolean valid,String code,int discountPercent,double subtotal,double discount,double total,String message) {}
    public CouponResult validate(String code,double subtotal){
        if(subtotal<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Add an item before applying a coupon.");
        if(code==null||!code.trim().equalsIgnoreCase("WELCOME10")) return new CouponResult(false,code==null?"":code.trim().toUpperCase(),0,subtotal,0,subtotal,"That code is not valid.");
        double discount=Math.round(subtotal*0.10*100.0)/100.0;
        return new CouponResult(true,"WELCOME10",10,subtotal,discount,Math.round((subtotal-discount)*100.0)/100.0,"10% welcome discount applied.");
    }
}
