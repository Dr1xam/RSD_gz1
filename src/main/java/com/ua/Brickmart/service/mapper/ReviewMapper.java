package com.ua.Brickmart.service.mapper;

import com.ua.Brickmart.domain.BrickReview;
import com.ua.Brickmart.domain.ReviewReply;
import com.ua.Brickmart.web.dto.ReplyDto;
import com.ua.Brickmart.web.dto.ReviewDto;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewDto toDto(BrickReview r) {
        return new ReviewDto(r.getId(), r.getBrickId(), r.getAuthor(), r.getRating(), r.getText(),
                r.getTags(), r.getCreatedAt(), r.getReplies().stream().map(this::toDto).toList());
    }

    public ReplyDto toDto(ReviewReply reply) {
        return new ReplyDto(reply.getAuthor(), reply.getText(), reply.getCreatedAt());
    }
}
