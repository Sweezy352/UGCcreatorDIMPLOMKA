package com.example.ugccreator.mapper;

// ============================================
// MAPPER (МАППЕР) - ApplicationMapper
// ============================================
// Отвечает за преобразование между Entity Application и DTO.
// При создании Entity принимаем объекты Blogger и AdCampaign отдельно —
// сервис находит их по ID из DTO и передаёт сюда готовыми.

import com.example.ugccreator.dto.ApplicationRequestDTO;
import com.example.ugccreator.dto.ApplicationResponseDTO;
import com.example.ugccreator.entity.AdCampaign;
import com.example.ugccreator.entity.Application;
import com.example.ugccreator.entity.Application.ApplicationStatus;
import com.example.ugccreator.entity.Blogger;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    // -----------------------------------------------
    // toEntity: RequestDTO + Blogger + AdCampaign → Entity
    // -----------------------------------------------
    // Статус при создании всегда PENDING — блогер только подал заявку,
    // заказчик ещё не принял решение.
    /** Преобразует DTO в сущность Application, связывая с блогером и кампанией */
    public Application toEntity(ApplicationRequestDTO dto, Blogger blogger, AdCampaign adCampaign) {
        Application application = new Application();
        application.setMessage(dto.getMessage());
        // При создании статус всегда PENDING — независимо от того, что передал клиент
        application.setStatus(ApplicationStatus.PENDING);
        application.setBlogger(blogger);
        application.setAdCampaign(adCampaign);
        return application;
    }

    // -----------------------------------------------
    // toResponseDTO: Entity → ResponseDTO
    // -----------------------------------------------
    // Из связанных объектов берём только нужные поля —
    // id и nickname блогера, id и title кампании.
    /** Преобразует сущность Application в DTO для отправки клиенту */
    public ApplicationResponseDTO toResponseDTO(Application application) {
        return ApplicationResponseDTO.builder()
                .id(application.getId())
                .message(application.getMessage())
                .status(application.getStatus())
                .bloggerId(application.getBlogger().getId())
                .bloggerNickname(application.getBlogger().getNickname())
                .adCampaignId(application.getAdCampaign().getId())
                .adCampaignTitle(application.getAdCampaign().getTitle())
                .build();
    }

    // -----------------------------------------------
    // updateStatus: обновление только статуса отклика
    // -----------------------------------------------
    // При обновлении отклика заказчик меняет только статус (APPROVED/REJECTED).
    // Менять блогера или кампанию после создания отклика не имеет смысла.
    /** Обновляет статус существующего отклика */
    public void updateStatus(Application application, ApplicationStatus status) {
        application.setStatus(status);
    }
}
