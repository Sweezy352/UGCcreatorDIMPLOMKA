package com.example.ugccreator.entity;

// ============================================
// ENTITY (СУЩНОСТЬ) - Класс Application (Отклик)
// ============================================
// Представляет отклик блогера на рекламную кампанию.
// Это центральная связующая сущность платформы:
//   Blogger (1) ←— (N) Application (N) —→ (1) AdCampaign
// Заказчик может одобрить или отклонить каждый отклик.
// Связан с таблицей "applications" в базе данных.

// === JPA АННОТАЦИИ ===
import jakarta.persistence.*;

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

// @Entity - говорит Spring/Hibernate, что этот класс является JPA-сущностью (таблицей в БД)
@Entity
// @Table - указывает имя таблицы в базе данных
@Table(name = "applications")
// @Data - Lombok генерирует геттеры, сеттеры, equals, hashCode, toString
@Data
// @NoArgsConstructor - Lombok генерирует конструктор без аргументов (требуется JPA)
@NoArgsConstructor
// @AllArgsConstructor - Lombok генерирует конструктор со всеми полями
@AllArgsConstructor
// @ToString - исключаем связанные объекты из toString, чтобы избежать рекурсии
@ToString(exclude = {"blogger", "adCampaign"})
public class Application {

    // @Id - помечает поле как первичный ключ таблицы
    // @GeneratedValue - значение генерируется автоматически (IDENTITY = автоинкремент)
    /** Уникальный идентификатор отклика */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Сопроводительное письмо блогера — почему он подходит для этой кампании */
    @Column(nullable = false, length = 3000)
    private String message;

    // @Enumerated(EnumType.STRING) - сохраняет enum как строку ("PENDING", "APPROVED", "REJECTED"),
    // а не как число — так данные читаемы напрямую в БД
    /** Статус отклика: PENDING (на рассмотрении), APPROVED (одобрен), REJECTED (отклонён) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    // @ManyToOne - много откликов может быть от одного блогера
    // @JoinColumn - указывает имя столбца внешнего ключа в таблице applications
    // fetch = LAZY - блогер загружается из БД только при обращении к полю (оптимизация)
    /** Блогер, который оставил этот отклик */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blogger_id", nullable = false)
    private Blogger blogger;

    // @ManyToOne - много откликов может быть на одну кампанию
    // @JoinColumn - указывает имя столбца внешнего ключа в таблице applications
    // fetch = LAZY - кампания загружается из БД только при обращении к полю (оптимизация)
    /** Рекламная кампания, на которую оставлен этот отклик */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ad_campaign_id", nullable = false)
    private AdCampaign adCampaign;

    // ============================================
    // ENUM - Статус отклика
    // ============================================
    // Перечисление возможных состояний отклика блогера.
    // Вложен в класс Application, так как используется только здесь.
    public enum ApplicationStatus {
        /** Отклик ожидает рассмотрения заказчиком */
        PENDING,
        /** Заказчик одобрил отклик — сотрудничество состоится */
        APPROVED,
        /** Заказчик отклонил отклик */
        REJECTED
    }
}
