package com.ua.Brickmart;

import com.ua.Brickmart.service.BrickService;
import com.ua.Brickmart.web.dto.BrickCardDto;
import com.ua.Brickmart.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BrickPaginationIntegrationTest {

    @Autowired private BrickService service;

    @Test
    void migrationsSeedAllBricks() {
        PageDto<BrickCardDto> page = service.findPage(null, PageRequest.of(0, 5));

        assertThat(page.totalElements()).isGreaterThanOrEqualTo(23);
        assertThat(page.content()).hasSize(5);
    }

    @Test
    void sortsByPriceDescending() {
        PageDto<BrickCardDto> page = service.findPage(null, PageRequest.of(0, 3, Sort.by("price").descending()));

        assertThat(page.content()).extracting(BrickCardDto::price)
                .isSortedAccordingTo((a, b) -> b.compareTo(a));
        assertThat(page.content().get(0).price()).isEqualByComparingTo(new BigDecimal("45.00"));
    }

    @Test
    void lastPageContainsRemainder() {
        PageDto<BrickCardDto> first = service.findPage(null, PageRequest.of(0, 10, Sort.by("id")));
        PageDto<BrickCardDto> last = service.findPage(null, PageRequest.of(first.totalPages() - 1, 10, Sort.by("id")));

        assertThat(last.content()).hasSize((int) (first.totalElements() - 10L * (first.totalPages() - 1)));
    }
}
