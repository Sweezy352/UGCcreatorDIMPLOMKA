package com.example.ugccreator.mapper;

// ============================================
// MAPPER (МАППЕР) - AdCampaignMapper
// ============================================
// Отвечает за преобразование между Entity AdCampaign и DTO.
// Особенность: при создании Entity нам нужен объект Customer —
// его передаём отдельным параметром (сервис найдёт его по customerId из DTO).

import com.example.ugccreator.dto.AdCampaignRequestDTO;
import com.example.ugccreator.dto.AdCampaignResponseDTO;
import com.example.ugccreator.entity.AdCampaign;
import com.example.ugccreator.entity.AdCampaign.CampaignStatus;
import com.example.ugccreator.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class AdCampaignMapper {

    // -----------------------------------------------
    // toEntity: RequestDTO + Customer → Entity
    // -----------------------------------------------
    // Принимаем объект Customer отдельно, потому что маппер не должен
    // обращаться к базе данных — это задача сервиса.
    /** Преобразует DTO в сущность AdCampaign, связывая с переданным заказчиком */
    public AdCampaign toEntity(AdCampaignRequestDTO dto, Customer customer) {
        AdCampaign campaign = new AdCampaign();
        campaign.setTitle(dto.getTitle());
        campaign.setProductDescription(dto.getProductDescription());
        campaign.setRequiredFollowers(dto.getRequiredFollowers());
        // Если статус не передан — по умолчанию ACTIVE
        campaign.setStatus(dto.getStatus() != null ? dto.getStatus() : CampaignStatus.ACTIVE);
        campaign.setCustomer(customer);
        return campaign;
    }

    // -----------------------------------------------
    // toResponseDTO: Entity → ResponseDTO
    // -----------------------------------------------
    // Из связанного объекта Customer берём только id и companyName —
    // не возвращаем весь объект, чтобы избежать глубокой вложенности JSON.
    /** Преобразует сущность AdCampaign в DTO для отправки клиенту */
    public AdCampaignResponseDTO toResponseDTO(AdCampaign campaign) {
        return AdCampaignResponseDTO.builder()
                .id(campaign.getId())
                .title(campaign.getTitle())
                .productDescription(campaign.getProductDescription())
                .requiredFollowers(campaign.getRequiredFollowers())
                .status(campaign.getStatus())
                .customerId(campaign.getCustomer().getId())
                .customerCompanyName(campaign.getCustomer().getCompanyName())
                .build();
    }

    // -----------------------------------------------
    // updateEntity: RequestDTO + Customer → существующий Entity
    // -----------------------------------------------
    /** Обновляет поля существующей сущности AdCampaign данными из DTO */
    public void updateEntity(AdCampaign campaign, AdCampaignRequestDTO dto, Customer customer) {
        campaign.setTitle(dto.getTitle());
        campaign.setProductDescription(dto.getProductDescription());
        campaign.setRequiredFollowers(dto.getRequiredFollowers());
        if (dto.getStatus() != null) {
            campaign.setStatus(dto.getStatus());
        }
        campaign.setCustomer(customer);
    }
}
