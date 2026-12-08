package com.ua.Brickmart.service;

import com.ua.Brickmart.exception.BrickNotFoundException;
import com.ua.Brickmart.exception.ReviewNotFoundException;
import com.ua.Brickmart.repository.BrickRepository;
import com.ua.Brickmart.repository.BrickReviewRepository;
import com.ua.Brickmart.service.mapper.ReviewMapper;
import com.ua.Brickmart.web.dto.ReplyRequest;
import com.ua.Brickmart.web.dto.ReviewRequest;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BrickReviewServiceImplTest {

    private final BrickReviewRepository reviewRepository = mock(BrickReviewRepository.class);
    private final BrickRepository brickRepository = mock(BrickRepository.class);
    private final BrickReviewService service =
            new BrickReviewServiceImpl(reviewRepository, brickRepository, new ReviewMapper());

    @Test
    void add_toMissingBrick_throwsAndDoesNotSave() {
        when(brickRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.add(5L, new ReviewRequest("Олег", 5, "Текст", null)))
                .isInstanceOf(BrickNotFoundException.class);
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void addReply_toMissingReview_throws() {
        when(reviewRepository.findById("abc")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addReply("abc", new ReplyRequest("Менеджер", "Текст")))
                .isInstanceOf(ReviewNotFoundException.class);
    }

    @Test
    void delete_missingReview_throws() {
        when(reviewRepository.existsById("abc")).thenReturn(false);

        assertThatThrownBy(() -> service.delete("abc")).isInstanceOf(ReviewNotFoundException.class);
        verify(reviewRepository, never()).deleteById(any());
    }
}
