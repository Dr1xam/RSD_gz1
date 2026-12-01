package com.ua.Brickmart.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;
    @Column(nullable = false)
    private String city;
    private String phone;
    private String email;
    @Column(precision = 2, scale = 1)
    private BigDecimal rating;     // рейтинг 0.0–5.0
    private Integer deliveryDays;  // строк доставки в днях
    private String logoUrl;        // логотип (для картки)
    @Column(nullable = false)
    private String specialization; // тип цегли, яку постачає (для фільтра)

    public Supplier() {
    }

    public Supplier(Long id, String companyName, String city, String phone,
                    String email, BigDecimal rating, Integer deliveryDays, String logoUrl,
                    String specialization) {
        this.id = id;
        this.companyName = companyName;
        this.city = city;
        this.phone = phone;
        this.email = email;
        this.rating = rating;
        this.deliveryDays = deliveryDays;
        this.logoUrl = logoUrl;
        this.specialization = specialization;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getDeliveryDays() {
        return deliveryDays;
    }

    public void setDeliveryDays(Integer deliveryDays) {
        this.deliveryDays = deliveryDays;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
