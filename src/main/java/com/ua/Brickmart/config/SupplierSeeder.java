package com.ua.Brickmart.config;

import com.ua.Brickmart.domain.Supplier;
import com.ua.Brickmart.repository.SupplierRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SupplierSeeder implements ApplicationRunner {

    private final SupplierRepository repository;

    public SupplierSeeder(SupplierRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return; // дані вже є в БД — не дублюємо при перезапуску
        }
        repository.save(new Supplier(null, "Керамейя", "Житомир", "+380412000101",
                "sales@kerameya.ua", new BigDecimal("4.7"), 2, "/logos/kerameya.png", "Керамічна"));
        repository.save(new Supplier(null, "Євротон", "Київ", "+380442000202",
                "order@euroton.ua", new BigDecimal("4.5"), 1, "/logos/euroton.png", "Керамічна"));
        repository.save(new Supplier(null, "Сілікат-Буд", "Львів", "+380322000303",
                "info@silikat-bud.ua", new BigDecimal("4.1"), 3, "/logos/silikat-bud.png", "Силікатна"));
        repository.save(new Supplier(null, "Клінкер Плюс", "Харків", "+380572000404",
                "hello@klinker.plus", new BigDecimal("4.9"), 4, "/logos/klinker-plus.png", "Клінкерна"));
        repository.save(new Supplier(null, "Вогнетрив", "Житомир", "+380412000505",
                "sale@vognetryv.ua", new BigDecimal("3.8"), 5, "/logos/vognetryv.png", "Шамотна"));
    }
}
