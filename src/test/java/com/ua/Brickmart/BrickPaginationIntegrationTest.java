package com.ua.Brickmart;

import com.ua.Brickmart.service.BrickService;
import com.ua.Brickmart.web.dto.BrickCardDto;
import com.ua.Brickmart.web.dto.BrickRequest;
import com.ua.Brickmart.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BrickPaginationIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired private BrickService service;

    private void createBricks(int count, String brickType) {
        for (int i = 1; i <= count; i++) {
            service.create(new BrickRequest("Цегла " + brickType + " " + i, "Виробник",
                    new BigDecimal(10 + i), 3000, brickType, null, null));
        }
    }

    @Test
    void twentyFiveBricksGiveThreePagesOfTen() {
        createBricks(25, "Керамічна");

        PageDto<BrickCardDto> first = service.findPage(null, PageRequest.of(0, 10));
        PageDto<BrickCardDto> last = service.findPage(null, PageRequest.of(2, 10));

        assertThat(first.content()).hasSize(10);
        assertThat(first.totalElements()).isEqualTo(25);
        assertThat(first.totalPages()).isEqualTo(3);
        assertThat(last.content()).hasSize(5);
    }

    @Test
    void sortsByPriceDescending() {
        createBricks(5, "Керамічна");

        PageDto<BrickCardDto> page = service.findPage(null, PageRequest.of(0, 3, Sort.by("price").descending()));

        assertThat(page.content()).extracting(BrickCardDto::price)
                .containsExactly(new BigDecimal("15.00"), new BigDecimal("14.00"), new BigDecimal("13.00"));
    }

    @Test
    void filtersByTypeWithPaging() {
        createBricks(4, "Шамотна");
        createBricks(6, "Клінкерна");

        PageDto<BrickCardDto> page = service.findPage("шамотна", PageRequest.of(0, 3));

        assertThat(page.totalElements()).isEqualTo(4);
        assertThat(page.totalPages()).isEqualTo(2);
        assertThat(page.content()).allMatch(c -> c.name().startsWith("Цегла Шамотна"));
    }
}
