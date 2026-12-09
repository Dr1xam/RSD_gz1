package com.ua.Brickmart.service;

import com.ua.Brickmart.domain.BrickReview;
import com.ua.Brickmart.domain.ReviewReply;
import com.ua.Brickmart.exception.BrickNotFoundException;
import com.ua.Brickmart.exception.ReviewNotFoundException;
import com.ua.Brickmart.repository.BrickRepository;
import com.ua.Brickmart.repository.BrickReviewRepository;
import com.ua.Brickmart.service.mapper.ReviewMapper;
import com.ua.Brickmart.web.dto.ReplyRequest;
import com.ua.Brickmart.web.dto.ReviewDto;
import com.ua.Brickmart.web.dto.ReviewRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class BrickReviewServiceImpl implements BrickReviewService {

    private final BrickReviewRepository reviewRepository;
    private final BrickRepository brickRepository;
    private final ReviewMapper mapper;

    public BrickReviewServiceImpl(BrickReviewRepository reviewRepository, BrickRepository brickRepository,
                                  ReviewMapper mapper) {
        this.reviewRepository = reviewRepository;
        this.brickRepository = brickRepository;
        this.mapper = mapper;
    }

    @Override
    public List<ReviewDto> findByBrick(Long brickId) {
        requireBrick(brickId);
        return reviewRepository.findByBrickIdOrderByCreatedAtDescIdDesc(brickId).stream()
                .map(mapper::toDto).toList();
    }

    @Override
    public ReviewDto add(Long brickId, ReviewRequest request) {
        requireBrick(brickId);
        BrickReview review = new BrickReview(brickId, request.author(), request.rating(), request.text(),
                request.tags(), Instant.now());
        return mapper.toDto(reviewRepository.save(review));
    }

    @Override
    public ReviewDto addReply(String reviewId, ReplyRequest request) {
        BrickReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        review.getReplies().add(new ReviewReply(request.author(), request.text(), Instant.now()));
        return mapper.toDto(reviewRepository.save(review));
    }

    @Override
    public List<ReviewDto> findByReplyAuthor(String author) {
        return reviewRepository.findByRepliesAuthorOrderByCreatedAtDesc(author).stream()
                .map(mapper::toDto).toList();
    }

    @Override
    public void delete(String reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new ReviewNotFoundException(reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    private void requireBrick(Long brickId) {
        if (!brickRepository.existsById(brickId)) {
            throw new BrickNotFoundException(brickId);
        }
    }
}
