package com.ua.Brickmart.service;

import com.ua.Brickmart.domain.Brick;
import com.ua.Brickmart.exception.BrickNotFoundException;
import com.ua.Brickmart.repository.BrickRepository;
import com.ua.Brickmart.service.mapper.BrickMapper;
import com.ua.Brickmart.web.dto.BrickCardDto;
import com.ua.Brickmart.web.dto.BrickDetailDto;
import com.ua.Brickmart.web.dto.BrickRequest;
import com.ua.Brickmart.web.dto.BrickTypeCountDto;
import com.ua.Brickmart.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BrickServiceImpl implements BrickService {

    private final BrickRepository repository;
    private final BrickMapper mapper;

    public BrickServiceImpl(BrickRepository repository, BrickMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public BrickDetailDto findById(Long id) {
        Brick brick = repository.findById(id)
                .orElseThrow(() -> new BrickNotFoundException(id));
        return mapper.toDetail(brick);
    }

    @Override
    public List<BrickCardDto> findAll(String brickType) {
        List<Brick> bricks = (brickType == null || brickType.isBlank())
                ? repository.findAll()
                : repository.findByBrickType(brickType);
        return bricks.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<BrickCardDto> findPage(String brickType, String manufacturer, Pageable pageable) {
        boolean byType = brickType != null && !brickType.isBlank();
        boolean byManufacturer = manufacturer != null && !manufacturer.isBlank();
        Page<Brick> page;
        if (byManufacturer) {
            page = repository.filter(byType ? brickType : null, manufacturer.trim(), pageable);
        } else if (byType) {
            page = repository.findByBrickType(brickType, pageable);
        } else {
            page = repository.findAll(pageable);
        }
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public List<BrickCardDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.search(query.trim()).stream().map(mapper::toCard).toList();
    }

    @Override
    public BrickTypeCountDto countByType(String brickType) {
        return new BrickTypeCountDto(brickType, repository.countByBrickType(brickType));
    }

    @Override
    @Transactional
    public BrickDetailDto create(BrickRequest request) {
        Brick brick = mapper.toDomain(request);
        brick.setId(null);
        return mapper.toDetail(repository.save(brick));
    }

    @Override
    @Transactional
    public BrickDetailDto update(Long id, BrickRequest request) {
        repository.findById(id).orElseThrow(() -> new BrickNotFoundException(id));
        Brick brick = mapper.toDomain(request);
        brick.setId(id);
        return mapper.toDetail(repository.save(brick));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new BrickNotFoundException(id);
        }
    }
}
