package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - ApplicationRequestDTO
// ============================================
// Объект для приёма данных при создании/обновлении отклика.
// Клиент передаёт bloggerId и adCampaignId — сервис сам найдёт
// соответствующие сущности и проверит бизнес-правила
// (достаточно ли подписчиков у блогера, активна ли кампания).

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// === ВАЛИДАЦИЯ ===
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.example.ugccreator.entity.Application.ApplicationStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRequestDTO {

    // @Size - ограничение длины сопроводительного письма
    /** Сопроводительное письмо блогера — обязательное поле */
    @NotBlank(message = "Сопроводительное письмо не может быть пустым")
    @Size(min = 10, max = 3000, message = "Письмо должно содержать от 10 до 3000 символов")
    private String message;

    /** Статус отклика — при создании игнорируется (всегда PENDING), используется при обновлении */
    private ApplicationStatus status;

    /** ID блогера, который откликается — обязательное поле */
    @NotNull(message = "ID блогера обязателен")
    private Long bloggerId;

    /** ID рекламной кампании — обязательное поле */
    @NotNull(message = "ID кампании обязателен")
    private Long adCampaignId;
}
