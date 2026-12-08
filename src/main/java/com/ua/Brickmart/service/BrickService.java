package com.ua.Brickmart.service;

import com.ua.Brickmart.web.dto.BrickCardDto;
import com.ua.Brickmart.web.dto.BrickDetailDto;
import com.ua.Brickmart.web.dto.BrickRequest;
import com.ua.Brickmart.web.dto.BrickTypeCountDto;
import com.ua.Brickmart.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface BrickService {
    BrickDetailDto findById(Long id);
    List<BrickCardDto> findAll(String brickType);
    PageDto<BrickCardDto> findPage(String brickType, String manufacturer, Pageable pageable);
    List<BrickCardDto> search(String query);
    default PageDto<BrickCardDto> findPage(String brickType, Pageable pageable) {
        return findPage(brickType, null, pageable);
    }

    BrickTypeCountDto countByType(String brickType);
    BrickDetailDto create(BrickRequest request);
    BrickDetailDto update(Long id, BrickRequest request);
    void delete(Long id);
}
