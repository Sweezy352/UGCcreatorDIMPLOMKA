package com.example.ugccreator.entity;

// ============================================
// ENTITY (СУЩНОСТЬ) - Класс AdCampaign (Рекламная кампания)
// ============================================
// Представляет рекламное объявление, которое заказчик размещает
// на платформе. Блогеры могут откликаться на кампанию, если
// их количество подписчиков >= requiredFollowers.
// Связан с таблицей "ad_campaigns" в базе данных.

// === JPA АННОТАЦИИ ===
import jakarta.persistence.*;

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

// @Entity - говорит Spring/Hibernate, что этот класс является JPA-сущностью (таблицей в БД)
@Entity
// @Table - указывает имя таблицы в базе данных
@Table(name = "ad_campaigns")
// @Data - Lombok генерирует геттеры, сеттеры, equals, hashCode, toString
@Data
// @NoArgsConstructor - Lombok генерирует конструктор без аргументов (требуется JPA)
@NoArgsConstructor
// @AllArgsConstructor - Lombok генерирует конструктор со всеми полями
@AllArgsConstructor
// @ToString - исключаем связанные объекты из toString, чтобы избежать рекурсии
@ToString(exclude = {"customer", "applications"})
public class AdCampaign {

    // @Id - помечает поле как первичный ключ таблицы
    // @GeneratedValue - значение генерируется автоматически (IDENTITY = автоинкремент)
    /** Уникальный идентификатор кампании */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название рекламной кампании */
    @Column(nullable = false)
    private String title;

    /** Описание продукта или услуги, которую нужно рекламировать */
    @Column(nullable = false, length = 2000)
    private String productDescription;

    /** Минимальное количество подписчиков, необходимое для отклика */
    @Column(nullable = false)
    private Integer requiredFollowers;

    // @Enumerated(EnumType.STRING) - сохраняет enum как строку ("ACTIVE", "CLOSED"),
    // а не как число (0, 1) — так данные читаемы напрямую в БД
    /** Статус кампании: ACTIVE (активна) или CLOSED (закрыта) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CampaignStatus status = CampaignStatus.ACTIVE;

    // @ManyToOne - много кампаний принадлежат одному заказчику
    // @JoinColumn - указывает имя столбца внешнего ключа в таблице ad_campaigns
    // fetch = LAZY - заказчик загружается из БД только при обращении к полю (оптимизация)
    /** Заказчик, которому принадлежит эта кампания */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // @OneToMany - одна кампания может иметь много откликов
    // mappedBy = "adCampaign" - поле "adCampaign" в классе Application владеет связью
    // cascade = ALL - все операции каскадируются на дочерние отклики
    // orphanRemoval = true - удалённые из списка отклики удаляются из БД
    /** Список откликов на эту кампанию */
    @OneToMany(mappedBy = "adCampaign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Application> applications = new ArrayList<>();

    // ============================================
    // ENUM - Статус рекламной кампании
    // ============================================
    // Перечисление возможных состояний кампании.
    // Вложен в класс AdCampaign, так как используется только здесь.
    public enum CampaignStatus {
        /** Кампания активна — блогеры могут откликаться */
        ACTIVE,
        /** Кампания закрыта — отклики больше не принимаются */
        CLOSED
    }
}
