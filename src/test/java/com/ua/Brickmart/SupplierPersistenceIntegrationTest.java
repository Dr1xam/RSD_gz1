package com.ua.Brickmart;

import com.ua.Brickmart.exception.SupplierNotFoundException;
import com.ua.Brickmart.repository.SupplierRepository;
import com.ua.Brickmart.service.SupplierService;
import com.ua.Brickmart.web.dto.PageDto;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupplierPersistenceIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired private SupplierService service;
    @Autowired private SupplierRepository repository;

    private SupplierRequest request(String companyName, String specialization) {
        return new SupplierRequest(companyName, "Одеса", "+380482000606", "sales@budmaister.ua",
                new BigDecimal("4.3"), 2, "/logos/budmaister.png", specialization);
    }

    @Test
    void startsWithEmptyTable() {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void createdSupplierIsStoredInPostgres() {
        SupplierDetailDto created = service.create(request("Будмайстер", "Керамічна"));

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
        service.create(request("Вогнетрив", "Шамотна"));
        service.create(request("Керамейя", "Керамічна"));

        assertThat(service.findAll("шамотна"))
                .extracting(SupplierCardDto::companyName)
                .containsExactlyInAnyOrder("Пічник", "Вогнетрив");
    }

    @Test
    void pageFiltersAndSortsWithQuery() {
        service.create(request("Бета", "Клінкерна"));
        service.create(request("Альфа", "Клінкерна"));
        service.create(request("Гамма", "Силікатна"));

        PageDto<SupplierCardDto> page = service.findPage("клінкерна",
                PageRequest.of(0, 10, Sort.by("companyName")));

        assertThat(page.content()).extracting(SupplierCardDto::companyName).containsExactly("Альфа", "Бета");
        assertThat(page.totalElements()).isEqualTo(2);
        assertThat(service.findPage(null, PageRequest.of(0, 10)).totalElements()).isEqualTo(3);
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
