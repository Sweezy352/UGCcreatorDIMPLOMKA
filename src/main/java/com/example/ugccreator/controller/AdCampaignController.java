package com.example.ugccreator.controller;

// ============================================
// CONTROLLER (КОНТРОЛЛЕР) - AdCampaignController
// ============================================
// REST API для работы с рекламными кампаниями.

import com.example.ugccreator.dto.AdCampaignRequestDTO;
import com.example.ugccreator.dto.AdCampaignResponseDTO;
import com.example.ugccreator.entity.AdCampaign.CampaignStatus;
import com.example.ugccreator.service.AdCampaignService;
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
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class AdCampaignController {

    private final AdCampaignService adCampaignService;

    /**
     * Получение списка кампаний с пагинацией и фильтрацией.
     * Параметры фильтрации (необязательные): status, customerId, title, followerCount.
     * Пример: GET /api/campaigns?status=ACTIVE&page=0&size=10&sort=requiredFollowers,asc
     * Пример поиска для блогера: GET /api/campaigns?followerCount=100000
     */
    @GetMapping
    public ResponseEntity<Page<AdCampaignResponseDTO>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String title,
            // followerCount — специальный фильтр: "покажи кампании доступные мне"
            @RequestParam(required = false) Integer followerCount) {

        if (followerCount != null) {
            return ResponseEntity.ok(adCampaignService.findAvailableForBlogger(followerCount, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(adCampaignService.findByStatus(status, pageable));
        }
        if (customerId != null) {
            return ResponseEntity.ok(adCampaignService.findByCustomer(customerId, pageable));
        }
        if (title != null) {
            return ResponseEntity.ok(adCampaignService.findByTitle(title, pageable));
        }
        return ResponseEntity.ok(adCampaignService.findAll(pageable));
    }

    /**
     * Получение кампании по ID.
     * Пример: GET /api/campaigns/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdCampaignResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(adCampaignService.findById(id));
    }

    /**
     * Создание новой рекламной кампании.
     * Пример тела запроса: {"title": "Реклама кроссовок", "productDescription": "...",
     *                        "requiredFollowers": 10000, "customerId": 1}
     */
    @PostMapping
    public ResponseEntity<AdCampaignResponseDTO> create(@Valid @RequestBody AdCampaignRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adCampaignService.create(dto));
    }

    /**
     * Полное обновление данных кампании по ID.
     * Пример: PUT /api/campaigns/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<AdCampaignResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody AdCampaignRequestDTO dto) {
        return ResponseEntity.ok(adCampaignService.update(id, dto));
    }

    /**
     * Удаление кампании по ID.
     * Пример: DELETE /api/campaigns/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        adCampaignService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
