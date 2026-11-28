package com.glassmart.store.controller;

import com.glassmart.store.service.DealService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController @RequestMapping("/api/deals")
public class DealController {
    private final DealService deals;
    public DealController(DealService deals){this.deals=deals;}
    @GetMapping("/today") public Map<String,Object> today(){return deals.today();}
}
