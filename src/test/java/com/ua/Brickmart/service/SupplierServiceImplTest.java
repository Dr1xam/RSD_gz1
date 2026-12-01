package com.ua.Brickmart.service;

import com.ua.Brickmart.domain.Supplier;
import com.ua.Brickmart.exception.SupplierNotFoundException;
import com.ua.Brickmart.repository.SupplierRepository;
import com.ua.Brickmart.service.mapper.SupplierMapper;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.SupplierRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SupplierServiceImplTest {

    private final SupplierRepository repository = mock(SupplierRepository.class);
    private final SupplierMapper mapper = mock(SupplierMapper.class);
    private final SupplierService service = new SupplierServiceImpl(repository, mapper);

    private Supplier sampleSupplier() {
        return new Supplier(1L, "Керамейя", "Житомир", "+380412000101", "sales@kerameya.ua",
                new BigDecimal("4.7"), 2, "/logos/kerameya.png", "Керамічна");
    }

    private SupplierDetailDto sampleDetail(Long id) {
        return new SupplierDetailDto(id, "Керамейя", "Житомир", "+380412000101", "sales@kerameya.ua",
                new BigDecimal("4.7"), 2, "/logos/kerameya.png", "Керамічна");
    }

    private SupplierRequest sampleRequest() {
        return new SupplierRequest("Керамейя", "Житомир", "+380412000101", "sales@kerameya.ua",
                new BigDecimal("4.7"), 2, "/logos/kerameya.png", "Керамічна");
    }

    @Test
    void findById_returnsDetail() {
        Supplier supplier = sampleSupplier();
        when(repository.findById(1L)).thenReturn(Optional.of(supplier));
        when(mapper.toDetail(supplier)).thenReturn(sampleDetail(1L));

        SupplierDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.companyName()).isEqualTo("Керамейя");
        verify(mapper).toDetail(supplier);
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(SupplierNotFoundException.class)
                .hasMessageContaining("999");
        verifyNoInteractions(mapper);
    }

    @Test
    void findAll_withoutSpecialization_returnsAll() {
        Supplier supplier = sampleSupplier();
        SupplierCardDto card = new SupplierCardDto(1L, "Керамейя", "Житомир",
                new BigDecimal("4.7"), "Керамічна", "/logos/kerameya.png");
        when(repository.findAll()).thenReturn(List.of(supplier));
        when(mapper.toCard(supplier)).thenReturn(card);

        assertThat(service.findAll(null)).containsExactly(card);
        verify(repository, never()).findBySpecialization(any());
    }

    @Test
    void findAll_withSpecialization_usesFilter() {
        when(repository.findBySpecialization("Шамотна")).thenReturn(List.of());

        assertThat(service.findAll("Шамотна")).isEmpty();
        verify(repository, never()).findAll();
    }

    @Test
    void create_savesAndReturnsWithAssignedId() {
        SupplierRequest request = sampleRequest();
        Supplier fromRequest = new Supplier();
        fromRequest.setId(77L); // сервіс має скинути id, навіть якщо маппер його поставив
        when(mapper.toDomain(request)).thenReturn(fromRequest);
        when(repository.save(fromRequest)).thenAnswer(inv -> {
            Supplier s = inv.getArgument(0);
            assertThat(s.getId()).isNull();
            s.setId(6L);
            return s;
        });
        when(mapper.toDetail(fromRequest)).thenReturn(sampleDetail(6L));

        SupplierDetailDto dto = service.create(request);

        assertThat(dto.id()).isEqualTo(6L);
        verify(repository).save(fromRequest);
    }

    @Test
    void update_savesWithPathId() {
        SupplierRequest request = sampleRequest();
        Supplier fromRequest = new Supplier();
        when(repository.findById(1L)).thenReturn(Optional.of(sampleSupplier()));
        when(mapper.toDomain(request)).thenReturn(fromRequest);
        when(repository.save(fromRequest)).thenReturn(fromRequest);
        when(mapper.toDetail(fromRequest)).thenReturn(sampleDetail(1L));

        SupplierDetailDto dto = service.update(1L, request);

        assertThat(fromRequest.getId()).isEqualTo(1L);
        assertThat(dto.id()).isEqualTo(1L);
    }

    @Test
    void update_throwsWhenNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(42L, sampleRequest()))
                .isInstanceOf(SupplierNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_removesExisting() {
        when(repository.deleteById(3L)).thenReturn(true);

        service.delete(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(repository.deleteById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(7L))
                .isInstanceOf(SupplierNotFoundException.class);
    }
}
