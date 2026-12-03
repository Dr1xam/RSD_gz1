package com.ua.Brickmart.service.mapper;

import com.ua.Brickmart.domain.Supplier;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public SupplierCardDto toCard(Supplier s) {
        return new SupplierCardDto(s.getId(), s.getCompanyName(), s.getCity(),
                s.getRating(), s.getSpecialization(), s.getLogoUrl());
    }

    public SupplierDetailDto toDetail(Supplier s) {
        return new SupplierDetailDto(s.getId(), s.getCompanyName(), s.getCity(), s.getPhone(),
                s.getEmail(), s.getRating(), s.getDeliveryDays(), s.getLogoUrl(), s.getSpecialization());
    }

    public Supplier toDomain(SupplierRequest r) {
        Supplier s = new Supplier();
        s.setCompanyName(r.companyName());
        s.setCity(r.city());
        s.setPhone(r.phone());
        s.setEmail(r.email());
        s.setRating(r.rating());
        s.setDeliveryDays(r.deliveryDays());
        s.setLogoUrl(r.logoUrl());
        s.setSpecialization(r.specialization());
        return s;
    }
}
