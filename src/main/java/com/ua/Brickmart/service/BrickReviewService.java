package com.ua.Brickmart.service;

import com.ua.Brickmart.web.dto.ReplyRequest;
import com.ua.Brickmart.web.dto.ReviewDto;
import com.ua.Brickmart.web.dto.ReviewRequest;

import java.util.List;

public interface BrickReviewService {
    List<ReviewDto> findByBrick(Long brickId);
    ReviewDto add(Long brickId, ReviewRequest request);
    ReviewDto addReply(String reviewId, ReplyRequest request);
    List<ReviewDto> findByReplyAuthor(String author);
    void delete(String reviewId);
}
