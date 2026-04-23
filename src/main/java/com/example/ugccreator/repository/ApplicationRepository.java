package com.example.ugccreator.repository;

// ============================================
// REPOSITORY (РЕПОЗИТОРИЙ) - ApplicationRepository
// ============================================
// Интерфейс для работы с таблицей "applications" в базе данных.
// Содержит методы фильтрации откликов по статусу, блогеру и кампании.

import com.example.ugccreator.entity.Application;
import com.example.ugccreator.entity.Application.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// @Repository - помечает интерфейс как компонент слоя доступа к данным
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // findBy + Status → WHERE status = 'PENDING' (или 'APPROVED', 'REJECTED')
    /** Получение откликов по статусу с пагинацией */
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    // findBy + Blogger_Id → WHERE blogger_id = ?
    /** Получение всех откликов конкретного блогера */
    Page<Application> findByBloggerId(Long bloggerId, Pageable pageable);

    // findBy + AdCampaign_Id → WHERE ad_campaign_id = ?
    /** Получение всех откликов на конкретную кампанию */
    Page<Application> findByAdCampaignId(Long adCampaignId, Pageable pageable);

    // @Query - кастомный JPQL для комбинированной фильтрации по кампании и статусу
    /** Получение откликов на конкретную кампанию с фильтрацией по статусу */
    @Query("SELECT a FROM Application a WHERE a.adCampaign.id = :campaignId AND a.status = :status")
    Page<Application> findByAdCampaignIdAndStatus(
            @Param("campaignId") Long campaignId,
            @Param("status") ApplicationStatus status,
            Pageable pageable);

    // Проверка: уже ли этот блогер откликался на эту кампанию?
    // Используется в сервисе, чтобы не допустить дублирующихся откликов
    /** Проверка существования отклика от блогера на кампанию (защита от дублей) */
    boolean existsByBloggerIdAndAdCampaignId(Long bloggerId, Long adCampaignId);
}
