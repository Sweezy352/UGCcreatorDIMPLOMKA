package com.example.ugccreator.controller;

// ============================================
// CONTROLLER (КОНТРОЛЛЕР) - CustomerController
// ============================================
// REST API для работы с заказчиками.

import com.example.ugccreator.dto.CustomerRequestDTO;
import com.example.ugccreator.dto.CustomerResponseDTO;
import com.example.ugccreator.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Получение списка заказчиков с пагинацией.
     * Параметр фильтрации (необязательный): companyName.
     * Пример: GET /api/customers?companyName=Nike&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<CustomerResponseDTO>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) String companyName) {

        if (companyName != null) {
            return ResponseEntity.ok(customerService.findByCompanyName(companyName, pageable));
        }
        return ResponseEntity.ok(customerService.findAll(pageable));
    }

    /**
     * Получение заказчика по ID.
     * Пример: GET /api/customers/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    /**
     * Создание нового заказчика.
     * Пример тела запроса: {"companyName": "Nike", "email": "nike@example.com"}
     */
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> create(@Valid @RequestBody CustomerRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(dto));
    }

    /**
     * Полное обновление данных заказчика по ID.
     * Пример: PUT /api/customers/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO dto) {
        return ResponseEntity.ok(customerService.update(id, dto));
    }

    /**
     * Удаление заказчика по ID.
     * Пример: DELETE /api/customers/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
