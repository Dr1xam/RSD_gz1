package com.ua.Brickmart.web;

import com.ua.Brickmart.exception.SupplierNotFoundException;
import com.ua.Brickmart.service.SupplierService;
import com.ua.Brickmart.web.dto.SupplierCardDto;
import com.ua.Brickmart.web.dto.SupplierDetailDto;
import com.ua.Brickmart.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupplierController.class)
class SupplierControllerTest {

    private static final String VALID_JSON = """
            {"companyName":"Будмайстер","city":"Одеса","phone":"+380482000606",
             "email":"sales@budmaister.ua","rating":4.3,"deliveryDays":2,
             "logoUrl":"/logos/budmaister.png","specialization":"Керамічна"}
            """;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private SupplierService supplierService;

    private SupplierDetailDto detail(Long id, String companyName) {
        return new SupplierDetailDto(id, companyName, "Одеса", "+380482000606", "sales@budmaister.ua",
                new BigDecimal("4.3"), 2, "/logos/budmaister.png", "Керамічна");
    }

    @Test
    void list_returnsSuppliers() throws Exception {
        when(supplierService.findAll(null)).thenReturn(List.of(
                new SupplierCardDto(1L, "Керамейя", "Житомир", new BigDecimal("4.7"),
                        "Керамічна", "/logos/kerameya.png")));

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("Керамейя"))
                .andExpect(jsonPath("$[0].city").value("Житомир"));
    }

    @Test
    void list_filtersBySpecialization() throws Exception {
        when(supplierService.findAll("Клінкерна")).thenReturn(List.of(
                new SupplierCardDto(4L, "Клінкер Плюс", "Харків", new BigDecimal("4.9"),
                        "Клінкерна", "/logos/klinker-plus.png")));

        mockMvc.perform(get("/api/suppliers").param("specialization", "Клінкерна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].specialization").value("Клінкерна"));
    }

    @Test
    void getOne_returnsDetail() throws Exception {
        when(supplierService.findById(6L)).thenReturn(detail(6L, "Будмайстер"));

        mockMvc.perform(get("/api/suppliers/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sales@budmaister.ua"))
                .andExpect(jsonPath("$.deliveryDays").value(2));
    }

    @Test
    void getOne_returns404WhenMissing() throws Exception {
        when(supplierService.findById(999L)).thenThrow(new SupplierNotFoundException(999L));

        mockMvc.perform(get("/api/suppliers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201() throws Exception {
        when(supplierService.create(any())).thenReturn(detail(6L, "Будмайстер"));

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.companyName").value("Будмайстер"));
    }

    @Test
    void update_returns200() throws Exception {
        when(supplierService.update(eq(1L), any())).thenReturn(detail(1L, "Будмайстер"));

        mockMvc.perform(put("/api/suppliers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(supplierService.update(eq(42L), any())).thenThrow(new SupplierNotFoundException(42L));

        mockMvc.perform(put("/api/suppliers/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/suppliers/3"))
                .andExpect(status().isNoContent());

        verify(supplierService).delete(3L);
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new SupplierNotFoundException(7L)).when(supplierService).delete(7L);

        mockMvc.perform(delete("/api/suppliers/7"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getOne_returns404WithErrorBody() throws Exception {
        when(supplierService.findById(999L)).thenThrow(new SupplierNotFoundException(999L));

        mockMvc.perform(get("/api/suppliers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Постачальника з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void delete_returns404WithErrorBody() throws Exception {
        doThrow(new SupplierNotFoundException(7L)).when(supplierService).delete(7L);

        mockMvc.perform(delete("/api/suppliers/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Постачальника з id=7 не знайдено"));
    }

    @Test
    void create_returns400WithValidationDetails() throws Exception {
        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"companyName":"","city":"Одеса","email":"not-an-email",
                                 "rating":7,"deliveryDays":2,"specialization":"Керамічна"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Помилка валідації"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(3));

        verify(supplierService, never()).create(any());
    }

    @Test
    void update_returns400WhenDeliveryDaysNegative() throws Exception {
        mockMvc.perform(put("/api/suppliers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"companyName":"Керамейя","city":"Житомир","deliveryDays":-1,
                                 "specialization":"Керамічна"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("deliveryDays: строк доставки має бути додатним"));

        verify(supplierService, never()).update(any(), any());
    }

    @Test
    void page_passesFilterAndPageable() throws Exception {
        when(supplierService.findPage(eq("Керамічна"), any())).thenReturn(new PageDto<>(List.of(
                new SupplierCardDto(1L, "Керамейя", "Житомир", new BigDecimal("4.7"),
                        "Керамічна", "/logos/kerameya.png")), 1, 5, 8, 2));

        mockMvc.perform(get("/api/suppliers/page")
                        .param("specialization", "Керамічна")
                        .param("page", "1").param("size", "5").param("sort", "rating,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].companyName").value("Керамейя"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.totalPages").value(2));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(supplierService).findPage(eq("Керамічна"), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort().getOrderFor("rating").isDescending()).isTrue();
    }

    @Test
    void fastDelivery_returnsPageFromView() throws Exception {
        when(supplierService.findFastDelivery(any())).thenReturn(new PageDto<>(List.of(
                new SupplierCardDto(2L, "Євротон", "Київ", new BigDecimal("4.5"),
                        "Керамічна", "/logos/euroton.png")), 0, 1, 7, 7));

        mockMvc.perform(get("/api/suppliers/fast-delivery").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].companyName").value("Євротон"))
                .andExpect(jsonPath("$.totalElements").value(7));
    }
}
