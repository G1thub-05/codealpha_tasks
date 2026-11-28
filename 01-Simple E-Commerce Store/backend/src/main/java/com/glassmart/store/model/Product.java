package com.glassmart.store.model;

import jakarta.persistence.*;

@Entity @Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(length=1500) private String description;
    @Column(nullable=false) private String category;
    @Column(nullable=false) private double price;
    private Double compareAtPrice;
    private double rating;
    private Integer reviewCount;
    @Column(length=1000) private String imageUrl;
    private String badge;
    protected Product() {}
    public Product(String name,String description,String category,double price,double compareAtPrice,double rating,int reviewCount,String imageUrl,String badge){this.name=name;this.description=description;this.category=category;this.price=price;this.compareAtPrice=compareAtPrice;this.rating=rating;this.reviewCount=reviewCount;this.imageUrl=imageUrl;this.badge=badge;}
    public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;}
    public String getCategory(){return category;} public double getPrice(){return price;} public double getRating(){return rating;}
    public double getCompareAtPrice(){return compareAtPrice==null?0:compareAtPrice;} public int getReviewCount(){return reviewCount==null?0:reviewCount;} public String getImageUrl(){return imageUrl;} public String getBadge(){return badge;}
    public void setCompareAtPrice(double compareAtPrice){this.compareAtPrice=compareAtPrice;} public void setReviewCount(int reviewCount){this.reviewCount=reviewCount;}
}
