package com.ua.Brickmart;

import com.ua.Brickmart.service.BrickService;
import com.ua.Brickmart.service.SupplierService;
import com.ua.Brickmart.web.dto.BrickRequest;
import com.ua.Brickmart.web.dto.PageDto;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ViewAndFunctionIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired private SupplierService supplierService;
    @Autowired private BrickService brickService;

    private void supplier(String companyName, int deliveryDays) {
        supplierService.create(new SupplierRequest(companyName, "Київ", null, null,
                new BigDecimal("4.0"), deliveryDays, null, "Керамічна"));
    }

    private void brick(String brickType) {
        brickService.create(new BrickRequest("Цегла", "Виробник", new BigDecimal("10.00"),
                3000, brickType, null, null));
    }

    @Test
    void viewReturnsOnlyFastDeliveryOrderedByDays() {
        supplier("Повільний", 5);
        supplier("Завтра", 1);
        supplier("Післязавтра", 2);
        supplier("Ще один швидкий", 1);

        PageDto<SupplierCardDto> page = supplierService.findFastDelivery(PageRequest.of(0, 2));

        assertThat(page.totalElements()).isEqualTo(3);
        assertThat(page.totalPages()).isEqualTo(2);
        assertThat(page.content()).extracting(SupplierCardDto::companyName)
                .containsExactly("Завтра", "Ще один швидкий");
    }

    @Test
    void functionCountsBricksByTypeIgnoringCase() {
        brick("Шамотна");
        brick("Шамотна");
        brick("Клінкерна");

        assertThat(brickService.countByType("шамотна").count()).isEqualTo(2);
        assertThat(brickService.countByType("Силікатна").count()).isZero();
    }
}
