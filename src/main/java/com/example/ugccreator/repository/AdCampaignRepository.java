package com.example.ugccreator.repository;

// ============================================
// REPOSITORY (РЕПОЗИТОРИЙ) - AdCampaignRepository
// ============================================
// Интерфейс для работы с таблицей "ad_campaigns" в базе данных.
// Содержит методы фильтрации по статусу, порогу подписчиков и заказчику.

import com.example.ugccreator.entity.AdCampaign;
import com.example.ugccreator.entity.AdCampaign.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// @Repository - помечает интерфейс как компонент слоя доступа к данным
@Repository
public interface AdCampaignRepository extends JpaRepository<AdCampaign, Long> {

    // findBy + Status → WHERE status = 'ACTIVE' (или 'CLOSED')
    /** Получение кампаний по статусу с пагинацией */
    Page<AdCampaign> findByStatus(CampaignStatus status, Pageable pageable);

    // findBy + Customer_Id → WHERE customer_id = ?
    /** Получение всех кампаний конкретного заказчика */
    Page<AdCampaign> findByCustomerId(Long customerId, Pageable pageable);

    // @Query - кастомный JPQL: находим кампании, где requiredFollowers <= переданного значения.
    // Это ключевой запрос для блогеров: "покажи кампании, на которые я могу откликнуться"
    /** Поиск кампаний, доступных блогеру с указанным количеством подписчиков */
    @Query("SELECT c FROM AdCampaign c WHERE c.requiredFollowers <= :followerCount AND c.status = 'ACTIVE'")
    Page<AdCampaign> findAvailableForBlogger(@Param("followerCount") Integer followerCount, Pageable pageable);

    // Поиск по названию кампании — удобно для поиска через строку
    /** Поиск кампаний по названию (без учёта регистра, частичное совпадение) */
    Page<AdCampaign> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
