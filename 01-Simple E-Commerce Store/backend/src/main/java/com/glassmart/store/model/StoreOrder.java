package com.glassmart.store.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "store_orders")
public class StoreOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private StoreUser user;
    @Column(nullable=false,length=12000) private String itemsJson;
    @Column(nullable=false) private double total;
    private double subtotal;
    private double shipping;
    private double discount;
    private String couponCode;
    @Column(nullable=false) private String status = "PLACED";
    @Column(nullable=false) private Instant createdAt = Instant.now();
    @Column(nullable=false) private String shippingName;
    @Column(nullable=false) private String shippingAddress;
    protected StoreOrder() {}
    public StoreOrder(StoreUser user,String itemsJson,double subtotal,double shipping,double discount,String couponCode,double total,String shippingName,String shippingAddress){this.user=user;this.itemsJson=itemsJson;this.subtotal=subtotal;this.shipping=shipping;this.discount=discount;this.couponCode=couponCode;this.total=total;this.shippingName=shippingName;this.shippingAddress=shippingAddress;}
    public Long getId(){return id;} public double getTotal(){return total;} public double getSubtotal(){return subtotal;} public double getShipping(){return shipping;} public double getDiscount(){return discount;} public String getCouponCode(){return couponCode;} public String getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;} public String getItemsJson(){return itemsJson;}
}
