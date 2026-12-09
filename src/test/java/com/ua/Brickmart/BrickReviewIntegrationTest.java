package com.ua.Brickmart;

import com.ua.Brickmart.domain.BrickReview;
import com.ua.Brickmart.repository.BrickReviewRepository;
import com.ua.Brickmart.service.BrickService;
import com.ua.Brickmart.web.dto.BrickRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.Random.class)
class BrickReviewIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private BrickReviewRepository reviewRepository;
    @Autowired private BrickService brickService;

    @BeforeEach
    void cleanReviews() {
        reviewRepository.deleteAll();
    }

    private Long brick() {
        return brickService.create(new BrickRequest("Цегла рядова", "Керамейя", new BigDecimal("9.50"),
                3500, "Керамічна", null, null)).id();
    }

    private String review(Long brickId, String author, String text) throws Exception {
        String body = """
                {"author":"%s","rating":4,"text":"%s","tags":["фасад"]}
                """.formatted(author, text);
        String json = mockMvc.perform(post("/api/bricks/{id}/reviews", brickId)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.brickId").value(brickId))
                .andReturn().getResponse().getContentAsString();
        return json.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void addAndList_newestFirst() throws Exception {
        Long brickId = brick();
        Long otherBrickId = brick();
        review(brickId, "Олег", "Перший відгук");
        review(brickId, "Ірина", "Другий відгук");
        review(otherBrickId, "Петро", "Про іншу цеглу");

        mockMvc.perform(get("/api/bricks/{id}/reviews", brickId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].text").value("Другий відгук"))
                .andExpect(jsonPath("$[1].text").value("Перший відгук"))
                .andExpect(jsonPath("$[0].tags[0]").value("фасад"));
    }

    @Test
    void add_toMissingBrick_returns404AndSavesNothing() throws Exception {
        mockMvc.perform(post("/api/bricks/{id}/reviews", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Олег\",\"rating\":5,\"text\":\"Текст\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Цеглину з id=999 не знайдено"));

        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void list_forMissingBrick_returns404() throws Exception {
        mockMvc.perform(get("/api/bricks/{id}/reviews", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void add_withBlankTextAndBadRating_returns400() throws Exception {
        Long brickId = brick();

        mockMvc.perform(post("/api/bricks/{id}/reviews", brickId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Олег\",\"rating\":9,\"text\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasSize(2)));

        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void delete_removesDocument_thenReturns404() throws Exception {
        String id = review(brick(), "Олег", "Видалю");

        mockMvc.perform(delete("/api/reviews/{id}", id)).andExpect(status().isNoContent());
        assertThat(reviewRepository.existsById(id)).isFalse();
        mockMvc.perform(delete("/api/reviews/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void reply_isStoredInsideReview_andFoundByNestedField() throws Exception {
        Long brickId = brick();
        String withReply = review(brickId, "Олег", "Чи підійде для печі?");
        review(brickId, "Ірина", "Без відповіді");

        mockMvc.perform(post("/api/reviews/{id}/replies", withReply)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Менеджер\",\"text\":\"Для печі краще шамотна\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.replies", hasSize(1)))
                .andExpect(jsonPath("$.replies[0].author").value("Менеджер"));

        mockMvc.perform(get("/api/reviews").param("replyAuthor", "Менеджер"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(withReply));
    }

    @Test
    void reply_toMissingReview_returns404() throws Exception {
        mockMvc.perform(post("/api/reviews/{id}/replies", "000000000000000000000000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Менеджер\",\"text\":\"Текст\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void repository_crudAndDerivedQuery() {
        BrickReview older = reviewRepository.save(new BrickReview(7L, "А", 3, "Старий", List.of(),
                Instant.parse("2026-01-01T10:00:00Z")));
        BrickReview newer = reviewRepository.save(new BrickReview(7L, "Б", 5, "Новий", List.of("міцна"),
                Instant.parse("2026-02-01T10:00:00Z")));
        reviewRepository.save(new BrickReview(8L, "В", 4, "Інша цегла", List.of(), Instant.now()));

        assertThat(reviewRepository.findByBrickIdOrderByCreatedAtDescIdDesc(7L))
                .extracting(BrickReview::getId).containsExactly(newer.getId(), older.getId());

        newer.setText("Новий (змінено)");
        reviewRepository.save(newer);
        assertThat(reviewRepository.findById(newer.getId())).get()
                .extracting(BrickReview::getText).isEqualTo("Новий (змінено)");

        reviewRepository.deleteById(older.getId());
        assertThat(reviewRepository.findByBrickIdOrderByCreatedAtDescIdDesc(7L)).hasSize(1);
    }
}
