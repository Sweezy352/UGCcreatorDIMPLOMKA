package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - AdCampaignRequestDTO
// ============================================
// Объект для приёма данных при создании/обновлении рекламной кампании.
// Клиент передаёт customerId (ID заказчика), а не весь объект Customer —
// это стандартная практика REST API.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// === ВАЛИДАЦИЯ ===
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.ugccreator.entity.AdCampaign.CampaignStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdCampaignRequestDTO {

    /** Название кампании — обязательное поле */
    @NotBlank(message = "Название кампании не может быть пустым")
    private String title;

    /** Описание продукта — обязательное поле */
    @NotBlank(message = "Описание продукта не может быть пустым")
    private String productDescription;

    // @Min(1) - минимальный порог подписчиков должен быть хотя бы 1
    /** Минимальное количество подписчиков для отклика — обязательное поле */
    @NotNull(message = "Минимальное количество подписчиков обязательно")
    @Min(value = 1, message = "Минимальное количество подписчиков должно быть больше 0")
    private Integer requiredFollowers;

    /** Статус кампании: ACTIVE или CLOSED. Если не указан — будет ACTIVE по умолчанию */
    private CampaignStatus status;

    /** ID заказчика, которому принадлежит кампания — обязательное поле */
    @NotNull(message = "ID заказчика обязателен")
    private Long customerId;
}
