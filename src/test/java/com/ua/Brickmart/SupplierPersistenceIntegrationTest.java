package com.ua.Brickmart;

import com.ua.Brickmart.exception.SupplierNotFoundException;
import com.ua.Brickmart.repository.SupplierRepository;
import com.ua.Brickmart.service.SupplierService;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SupplierPersistenceIntegrationTest {

    @Autowired private SupplierService service;
    @Autowired private SupplierRepository repository;

    private SupplierRequest request(String companyName, String specialization) {
        return new SupplierRequest(companyName, "Одеса", "+380482000606", "sales@budmaister.ua",
                new BigDecimal("4.3"), 2, "/logos/budmaister.png", specialization);
    }

    @Test
    void migrationsFillDatabase() {
        assertThat(repository.findAll()).hasSizeGreaterThanOrEqualTo(5);
    }

    @Test
    void createdSupplierIsStoredInPostgres() {
        SupplierDetailDto created = service.create(request("Будмайстер", "Керамічна"));

        assertThat(created.id()).isNotNull();
        assertThat(repository.findById(created.id()))
                .get()
                .satisfies(s -> {
                    assertThat(s.getCompanyName()).isEqualTo("Будмайстер");
                    assertThat(s.getRating()).isEqualByComparingTo("4.3");
                });
    }

    @Test
    void filterBySpecializationIgnoresCase() {
        service.create(request("Пічник", "Шамотна"));

        assertThat(service.findAll("шамотна"))
                .extracting(SupplierCardDto::companyName)
                .contains("Пічник", "Вогнетрив");
    }

    @Test
    void updateAndDeleteWorkAgainstDatabase() {
        Long id = service.create(request("Тимчасовий", "Силікатна")).id();

        SupplierDetailDto updated = service.update(id, request("Оновлений", "Силікатна"));
        assertThat(updated.companyName()).isEqualTo("Оновлений");

        service.delete(id);
        assertThat(repository.findById(id)).isEmpty();
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(SupplierNotFoundException.class);
    }
}
