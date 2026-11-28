package com.glassmart.store.controller;

import com.glassmart.store.service.CouponService;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/coupons")
public class CouponController {
    private final CouponService coupons;
    public CouponController(CouponService coupons){this.coupons=coupons;}
    public record CouponRequest(String code,double subtotal) {}
    @PostMapping("/validate") public CouponService.CouponResult validate(@RequestBody CouponRequest request){return coupons.validate(request.code(),request.subtotal());}
}
