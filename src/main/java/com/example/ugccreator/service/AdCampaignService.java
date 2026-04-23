package com.example.ugccreator.service;

// ============================================
// SERVICE (СЕРВИС) - AdCampaignService
// ============================================
// Содержит бизнес-логику для работы с рекламными кампаниями.

import com.example.ugccreator.dto.AdCampaignRequestDTO;
import com.example.ugccreator.dto.AdCampaignResponseDTO;
import com.example.ugccreator.entity.AdCampaign;
import com.example.ugccreator.entity.AdCampaign.CampaignStatus;
import com.example.ugccreator.entity.Customer;
import com.example.ugccreator.mapper.AdCampaignMapper;
import com.example.ugccreator.repository.AdCampaignRepository;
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
public class AdCampaignService {

    private final AdCampaignRepository adCampaignRepository;
    private final AdCampaignMapper adCampaignMapper;
    // Внедряем CustomerService для поиска заказчика по ID из DTO
    private final CustomerService customerService;

    /** Возвращает страницу всех кампаний */
    public Page<AdCampaignResponseDTO> findAll(Pageable pageable) {
        log.info("Получение списка кампаний, страница: {}", pageable.getPageNumber());
        return adCampaignRepository.findAll(pageable).map(adCampaignMapper::toResponseDTO);
    }

    /** Возвращает кампанию по ID */
    public AdCampaignResponseDTO findById(Long id) {
        log.info("Поиск кампании по ID: {}", id);
        return adCampaignMapper.toResponseDTO(getEntityById(id));
    }

    /** Фильтрация кампаний по статусу (ACTIVE / CLOSED) */
    public Page<AdCampaignResponseDTO> findByStatus(CampaignStatus status, Pageable pageable) {
        log.info("Поиск кампаний по статусу: {}", status);
        return adCampaignRepository.findByStatus(status, pageable).map(adCampaignMapper::toResponseDTO);
    }

    /** Получение всех кампаний конкретного заказчика */
    public Page<AdCampaignResponseDTO> findByCustomer(Long customerId, Pageable pageable) {
        log.info("Поиск кампаний заказчика с ID: {}", customerId);
        return adCampaignRepository.findByCustomerId(customerId, pageable).map(adCampaignMapper::toResponseDTO);
    }

    /** Поиск кампаний по названию (частичное совпадение) */
    public Page<AdCampaignResponseDTO> findByTitle(String title, Pageable pageable) {
        log.info("Поиск кампаний по названию: {}", title);
        return adCampaignRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(adCampaignMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Ключевой метод поиска: кампании доступные блогеру
    // -----------------------------------------------
    // Возвращает только ACTIVE кампании, где requiredFollowers <= followerCount блогера.
    // Используется блогером чтобы найти подходящие кампании для отклика.
    /** Поиск активных кампаний, доступных блогеру с указанным количеством подписчиков */
    public Page<AdCampaignResponseDTO> findAvailableForBlogger(Integer followerCount, Pageable pageable) {
        log.info("Поиск кампаний доступных для блогера с {} подписчиками", followerCount);
        return adCampaignRepository.findAvailableForBlogger(followerCount, pageable)
                .map(adCampaignMapper::toResponseDTO);
    }

    /** Создаёт новую рекламную кампанию */
    @Transactional
    public AdCampaignResponseDTO create(AdCampaignRequestDTO dto) {
        log.info("Создание кампании '{}' для заказчика ID: {}", dto.getTitle(), dto.getCustomerId());
        // Находим заказчика — если не существует, CustomerService выбросит EntityNotFoundException
        Customer customer = customerService.getEntityById(dto.getCustomerId());
        AdCampaign campaign = adCampaignMapper.toEntity(dto, customer);
        AdCampaign saved = adCampaignRepository.save(campaign);
        log.info("Кампания создана с ID: {}", saved.getId());
        return adCampaignMapper.toResponseDTO(saved);
    }

    /** Обновляет данные кампании по ID */
    @Transactional
    public AdCampaignResponseDTO update(Long id, AdCampaignRequestDTO dto) {
        log.info("Обновление кампании с ID: {}", id);
        AdCampaign campaign = getEntityById(id);
        Customer customer = customerService.getEntityById(dto.getCustomerId());
        adCampaignMapper.updateEntity(campaign, dto, customer);
        return adCampaignMapper.toResponseDTO(adCampaignRepository.save(campaign));
    }

    /** Удаляет кампанию по ID */
    @Transactional
    public void delete(Long id) {
        log.info("Удаление кампании с ID: {}", id);
        getEntityById(id);
        adCampaignRepository.deleteById(id);
    }

    /** Возвращает Entity AdCampaign по ID или выбрасывает исключение */
    public AdCampaign getEntityById(Long id) {
        return adCampaignRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Кампания с ID " + id + " не найдена"));
    }
}
