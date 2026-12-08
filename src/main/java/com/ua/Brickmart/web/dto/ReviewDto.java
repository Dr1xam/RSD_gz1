package com.ua.Brickmart.web.dto;

import java.time.Instant;
import java.util.List;

public record ReviewDto(String id, Long brickId, String author, Integer rating, String text,
                        List<String> tags, Instant createdAt, List<ReplyDto> replies) {
}
