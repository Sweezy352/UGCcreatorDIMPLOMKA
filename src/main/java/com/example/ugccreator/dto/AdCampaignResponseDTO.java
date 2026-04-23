package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - AdCampaignResponseDTO
// ============================================
// Объект для отправки данных кампании клиенту (ответ API).
// Вместо полного объекта Customer возвращаем только его id и companyName —
// это называется "плоский ответ" и избегает глубокой вложенности JSON.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.example.ugccreator.entity.AdCampaign.CampaignStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdCampaignResponseDTO {

    /** Уникальный идентификатор кампании */
    private Long id;

    /** Название кампании */
    private String title;

    /** Описание продукта */
    private String productDescription;

    /** Минимальное количество подписчиков для отклика */
    private Integer requiredFollowers;

    /** Статус кампании */
    private CampaignStatus status;

    /** ID заказчика */
    private Long customerId;

    /** Название компании заказчика — для удобства отображения */
    private String customerCompanyName;
}
