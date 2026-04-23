package com.example.ugccreator.service;

// ============================================
// SERVICE (СЕРВИС) - ApplicationService
// ============================================
// Содержит бизнес-логику для работы с откликами.
// Здесь сосредоточены ключевые бизнес-правила платформы:
//   1. Блогер не может откликнуться, если подписчиков меньше requiredFollowers
//   2. Нельзя откликнуться на закрытую кампанию (status = CLOSED)
//   3. Нельзя откликнуться на одну кампанию дважды

import com.example.ugccreator.dto.ApplicationRequestDTO;
import com.example.ugccreator.dto.ApplicationResponseDTO;
import com.example.ugccreator.entity.AdCampaign;
import com.example.ugccreator.entity.AdCampaign.CampaignStatus;
import com.example.ugccreator.entity.Application;
import com.example.ugccreator.entity.Application.ApplicationStatus;
import com.example.ugccreator.entity.Blogger;
import com.example.ugccreator.mapper.ApplicationMapper;
import com.example.ugccreator.repository.ApplicationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationMapper applicationMapper;
    // Внедряем сервисы для получения связанных сущностей по ID
    private final BloggerService bloggerService;
    private final AdCampaignService adCampaignService;

    /** Возвращает страницу всех откликов */
    public Page<ApplicationResponseDTO> findAll(Pageable pageable) {
        log.info("Получение списка откликов, страница: {}", pageable.getPageNumber());
        return applicationRepository.findAll(pageable).map(applicationMapper::toResponseDTO);
    }

    /** Возвращает отклик по ID */
    public ApplicationResponseDTO findById(Long id) {
        log.info("Поиск отклика по ID: {}", id);
        return applicationMapper.toResponseDTO(getEntityById(id));
    }

    /** Фильтрация откликов по статусу (PENDING / APPROVED / REJECTED) */
    public Page<ApplicationResponseDTO> findByStatus(ApplicationStatus status, Pageable pageable) {
        log.info("Поиск откликов по статусу: {}", status);
        return applicationRepository.findByStatus(status, pageable).map(applicationMapper::toResponseDTO);
    }

    /** Получение всех откликов конкретного блогера */
    public Page<ApplicationResponseDTO> findByBlogger(Long bloggerId, Pageable pageable) {
        log.info("Поиск откликов блогера с ID: {}", bloggerId);
        return applicationRepository.findByBloggerId(bloggerId, pageable).map(applicationMapper::toResponseDTO);
    }

    /** Получение всех откликов на конкретную кампанию */
    public Page<ApplicationResponseDTO> findByAdCampaign(Long adCampaignId, Pageable pageable) {
        log.info("Поиск откликов на кампанию с ID: {}", adCampaignId);
        return applicationRepository.findByAdCampaignId(adCampaignId, pageable).map(applicationMapper::toResponseDTO);
    }

    /** Получение откликов на кампанию с фильтрацией по статусу */
    public Page<ApplicationResponseDTO> findByAdCampaignAndStatus(Long adCampaignId, ApplicationStatus status, Pageable pageable) {
        log.info("Поиск откликов на кампанию ID: {} со статусом: {}", adCampaignId, status);
        return applicationRepository.findByAdCampaignIdAndStatus(adCampaignId, status, pageable)
                .map(applicationMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Создание отклика — главный метод с бизнес-проверками
    // -----------------------------------------------
    /** Создаёт отклик блогера на кампанию. Проверяет все бизнес-правила */
    @Transactional
    public ApplicationResponseDTO create(ApplicationRequestDTO dto) {
        log.info("Создание отклика: блогер ID={} на кампанию ID={}", dto.getBloggerId(), dto.getAdCampaignId());

        Blogger blogger = bloggerService.getEntityById(dto.getBloggerId());
        AdCampaign campaign = adCampaignService.getEntityById(dto.getAdCampaignId());

        // ===== БИЗНЕС-ПРАВИЛО 1 =====
        // Кампания должна быть активной — нельзя откликаться на закрытые кампании
        if (campaign.getStatus() == CampaignStatus.CLOSED) {
            throw new IllegalArgumentException(
                    "Нельзя откликнуться на закрытую кампанию '" + campaign.getTitle() + "'");
        }

        // ===== БИЗНЕС-ПРАВИЛО 2 =====
        // У блогера должно быть достаточно подписчиков для этой кампании
        if (blogger.getFollowerCount() < campaign.getRequiredFollowers()) {
            throw new IllegalArgumentException(String.format(
                    "Недостаточно подписчиков: у блогера %d, требуется %d для кампании '%s'",
                    blogger.getFollowerCount(), campaign.getRequiredFollowers(), campaign.getTitle()));
        }

        // ===== БИЗНЕС-ПРАВИЛО 3 =====
        // Блогер не может откликнуться на одну кампанию дважды
        if (applicationRepository.existsByBloggerIdAndAdCampaignId(blogger.getId(), campaign.getId())) {
            throw new IllegalArgumentException(
                    "Блогер '" + blogger.getNickname() + "' уже откликался на эту кампанию");
        }

        Application application = applicationMapper.toEntity(dto, blogger, campaign);
        Application saved = applicationRepository.save(application);
        log.info("Отклик создан с ID: {}", saved.getId());
        return applicationMapper.toResponseDTO(saved);
    }

    // -----------------------------------------------
    // Обновление статуса отклика
    // -----------------------------------------------
    // Заказчик принимает решение: APPROVED (одобрить) или REJECTED (отклонить).
    // Менять блогера или кампанию после создания отклика нельзя.
    /** Обновляет статус отклика (APPROVED / REJECTED) */
    @Transactional
    public ApplicationResponseDTO updateStatus(Long id, ApplicationStatus status) {
        log.info("Обновление статуса отклика ID: {} на {}", id, status);
        Application application = getEntityById(id);
        applicationMapper.updateStatus(application, status);
        return applicationMapper.toResponseDTO(applicationRepository.save(application));
    }

    /** Удаляет отклик по ID */
    @Transactional
    public void delete(Long id) {
        log.info("Удаление отклика с ID: {}", id);
        getEntityById(id);
        applicationRepository.deleteById(id);
    }

    /** Возвращает Entity Application по ID или выбрасывает исключение */
    public Application getEntityById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Отклик с ID " + id + " не найден"));
    }
}
