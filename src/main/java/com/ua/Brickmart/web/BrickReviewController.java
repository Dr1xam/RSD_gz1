package com.ua.Brickmart.web;

import com.ua.Brickmart.service.BrickReviewService;
import com.ua.Brickmart.web.dto.ReplyRequest;
import com.ua.Brickmart.web.dto.ReviewDto;
import com.ua.Brickmart.web.dto.ReviewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BrickReviewController {

    private final BrickReviewService reviewService;

    public BrickReviewController(BrickReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/bricks/{brickId}/reviews")
    public List<ReviewDto> list(@PathVariable Long brickId) {
        return reviewService.findByBrick(brickId);
    }

    @PostMapping("/bricks/{brickId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto add(@PathVariable Long brickId, @Valid @RequestBody ReviewRequest request) {
        return reviewService.add(brickId, request);
    }

    @GetMapping("/reviews")
    public List<ReviewDto> byReplyAuthor(@RequestParam String replyAuthor) {
        return reviewService.findByReplyAuthor(replyAuthor);
    }

    @PostMapping("/reviews/{reviewId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto addReply(@PathVariable String reviewId, @Valid @RequestBody ReplyRequest request) {
        return reviewService.addReply(reviewId, request);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
