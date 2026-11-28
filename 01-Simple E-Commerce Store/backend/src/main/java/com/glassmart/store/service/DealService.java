package com.glassmart.store.service;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
@Service public class DealService {
    public Map<String,Object> today(){
        Instant now=Instant.now(); Instant end=now.truncatedTo(ChronoUnit.HOURS).plus(13,ChronoUnit.HOURS);
        if(!end.isAfter(now))end=end.plus(1,ChronoUnit.DAYS);
        return Map.of("title","Today's Deals","endsAt",end,"promoCode","WELCOME10","welcomeDiscountPercent",10,"freeShippingThreshold",15000,"shippingFee",99);
    }
}
