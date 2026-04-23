package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - ApplicationResponseDTO
// ============================================
// Объект для отправки данных отклика клиенту (ответ API).
// Содержит краткую информацию о блогере и кампании —
// чтобы клиент не делал дополнительные запросы для отображения.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.example.ugccreator.entity.Application.ApplicationStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponseDTO {

    /** Уникальный идентификатор отклика */
    private Long id;

    /** Сопроводительное письмо блогера */
    private String message;

    /** Статус отклика: PENDING, APPROVED или REJECTED */
    private ApplicationStatus status;

    /** ID блогера */
    private Long bloggerId;

    /** Никнейм блогера — для удобства отображения */
    private String bloggerNickname;

    /** ID рекламной кампании */
    private Long adCampaignId;

    /** Название кампании — для удобства отображения */
    private String adCampaignTitle;
}
