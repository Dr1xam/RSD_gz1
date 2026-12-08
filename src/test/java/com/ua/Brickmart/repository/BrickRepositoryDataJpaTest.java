package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.Brick;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class BrickRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer db = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired private BrickJpaRepository repository;
    @Autowired private TestEntityManager em;

    @BeforeEach
    void clearSeed() {
        repository.deleteAllInBatch();
    }

    private Brick brick(String name, String manufacturer, String brickType, String description, String price) {
        Brick b = new Brick(null, name, manufacturer, new BigDecimal(price), 3000, null, description, brickType);
        em.persist(b);
        return b;
    }

    private List<String> names(List<Brick> bricks) {
        return bricks.stream().map(Brick::getName).toList();
    }

    @Test
    void search_findsByWord_notSubstring() {
        brick("Клінкерна цегла Графіт", "Фасад Плюс", "Клінкерна", "Темна цегла для фасаду.", "32.00");
        brick("Цегла рядова М150", "Керамейя", "Керамічна", "Для несучих стін.", "9.50");
        em.flush();

        assertThat(names(repository.searchFullText("графіт"))).containsExactly("Клінкерна цегла Графіт");
        assertThat(names(repository.searchFullText("ГРАФІТ"))).containsExactly("Клінкерна цегла Графіт");
        assertThat(repository.searchFullText("граф")).isEmpty();
        assertThat(repository.searchFullText("клінкер")).isEmpty();
    }

    @Test
    void search_severalWordsNarrowResult() {
        brick("Цегла шамотна ША-8", "Вогнетрив", "Шамотна", "Для печей і камінів.", "27.50");
        brick("Цегла силікатна М200", "Сілікат-Буд", "Силікатна", "Біла цегла.", "8.20");
        brick("Цегла рядова М150", "Керамейя", "Керамічна", "Для несучих стін.", "9.50");
        em.flush();

        assertThat(repository.searchFullText("цегла")).hasSize(3);
        assertThat(names(repository.searchFullText("цегла печей"))).containsExactly("Цегла шамотна ША-8");
        assertThat(repository.searchFullText("цегла басейну")).isEmpty();
    }

    @Test
    void search_ranksMoreRelevantFirst() {
        brick("Цегла облицювальна", "Євротон", "Керамічна", "Відтінок графіт під клінкер.", "14.80");
        brick("Графіт графіт преміум", "Клінкер Плюс", "Клінкерна", "Темна цегла.", "35.00");
        em.flush();

        assertThat(names(repository.searchFullText("графіт")))
                .containsExactly("Графіт графіт преміум", "Цегла облицювальна");
    }

    @Test
    void search_triggerRecalculatesVectorOnUpdate() {
        Brick b = brick("Цегла рядова", "Керамейя", "Керамічна", "Опис", "9.50");
        em.flush();
        assertThat(repository.searchFullText("ангоба")).isEmpty();

        b.setDescription("Покрита ангобою, тепер ангоба");
        em.flush();

        assertThat(names(repository.searchFullText("ангоба"))).containsExactly("Цегла рядова");
    }

    @Test
    void page_returnsRequestedSize() {
        for (int i = 1; i <= 25; i++) {
            brick("Цегла " + i, "Виробник", "Керамічна", null, String.valueOf(10 + i));
        }
        em.flush();

        Page<Brick> page = repository.findAll(PageRequest.of(0, 10, Sort.by("price").descending()));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent().get(0).getPrice()).isEqualByComparingTo("35");
    }

    @Test
    void derivedFilter_byTypeIgnoringCase() {
        brick("Шамотна 1", "Вогнетрив", "Шамотна", null, "20.00");
        brick("Шамотна 2", "Вогнетрив", "Шамотна", null, "21.00");
        brick("Силікатна", "Сілікат-Буд", "Силікатна", null, "8.00");
        em.flush();

        Page<Brick> page = repository.findByBrickTypeIgnoreCase("шамотна", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).allMatch(b -> b.getBrickType().equals("Шамотна"));
    }

    @Test
    void queryFilter_optionalTypeAndManufacturerPattern() {
        brick("А", "Євротон", "Керамічна", null, "10.00");
        brick("Б", "Євротон", "Клінкерна", null, "11.00");
        brick("В", "Керамейя", "Керамічна", null, "12.00");
        em.flush();
        PageRequest all = PageRequest.of(0, 10, Sort.by("name"));

        assertThat(repository.filter(null, null, all).getTotalElements()).isEqualTo(3);
        assertThat(names(repository.filter(null, "%євро%", all).getContent())).containsExactly("А", "Б");
        assertThat(names(repository.filter("керамічна", "%євро%", all).getContent())).containsExactly("А");
    }
}
