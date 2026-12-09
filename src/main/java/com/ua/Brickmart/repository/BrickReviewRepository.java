package com.ua.Brickmart.repository;

import com.ua.Brickmart.domain.BrickReview;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BrickReviewRepository extends MongoRepository<BrickReview, String> {
    List<BrickReview> findByBrickIdOrderByCreatedAtDescIdDesc(Long brickId);
    List<BrickReview> findByRepliesAuthorOrderByCreatedAtDesc(String author);
}
