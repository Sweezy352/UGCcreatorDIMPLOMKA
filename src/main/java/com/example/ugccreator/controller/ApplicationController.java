package com.example.ugccreator.controller;

// ============================================
// CONTROLLER (КОНТРОЛЛЕР) - ApplicationController
// ============================================
// REST API для работы с откликами блогеров на кампании.
// Особенность: обновление через PUT меняет только статус отклика.

import com.example.ugccreator.dto.ApplicationRequestDTO;
import com.example.ugccreator.dto.ApplicationResponseDTO;
import com.example.ugccreator.entity.Application.ApplicationStatus;
import com.example.ugccreator.service.ApplicationService;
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
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * Получение списка откликов с пагинацией и фильтрацией.
     * Параметры фильтрации (необязательные): status, bloggerId, adCampaignId.
     * Пример: GET /api/applications?status=PENDING&page=0&size=10
     * Пример: GET /api/applications?adCampaignId=1&status=APPROVED
     */
    @GetMapping
    public ResponseEntity<Page<ApplicationResponseDTO>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Long bloggerId,
            @RequestParam(required = false) Long adCampaignId) {

        // Комбинированный фильтр: кампания + статус
        if (adCampaignId != null && status != null) {
            return ResponseEntity.ok(applicationService.findByAdCampaignAndStatus(adCampaignId, status, pageable));
        }
        if (bloggerId != null) {
            return ResponseEntity.ok(applicationService.findByBlogger(bloggerId, pageable));
        }
        if (adCampaignId != null) {
            return ResponseEntity.ok(applicationService.findByAdCampaign(adCampaignId, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(applicationService.findByStatus(status, pageable));
        }
        return ResponseEntity.ok(applicationService.findAll(pageable));
    }

    /**
     * Получение отклика по ID.
     * Пример: GET /api/applications/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.findById(id));
    }

    /**
     * Создание нового отклика блогера на кампанию.
     * Статус автоматически устанавливается в PENDING.
     * Пример тела запроса: {"message": "Хочу рекламировать ваш продукт...",
     *                        "bloggerId": 1, "adCampaignId": 1}
     */
    @PostMapping
    public ResponseEntity<ApplicationResponseDTO> create(@Valid @RequestBody ApplicationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.create(dto));
    }

    /**
     * Обновление статуса отклика (APPROVED или REJECTED).
     * Передаётся статус как параметр запроса.
     * Пример: PUT /api/applications/1?status=APPROVED
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.updateStatus(id, status));
    }

    /**
     * Удаление отклика по ID.
     * Пример: DELETE /api/applications/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
