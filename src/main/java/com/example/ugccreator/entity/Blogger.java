package com.example.ugccreator.entity;

// ============================================
// ENTITY (СУЩНОСТЬ) - Класс Blogger (Блогер)
// ============================================
// Представляет блогера на платформе UGC-маркетплейса.
// Блогер может откликаться на рекламные кампании заказчиков.
// Связан с таблицей "bloggers" в базе данных.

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
@Table(name = "bloggers")
// @Data - Lombok генерирует геттеры, сеттеры, equals, hashCode, toString
@Data
// @NoArgsConstructor - Lombok генерирует конструктор без аргументов (требуется JPA)
@NoArgsConstructor
// @AllArgsConstructor - Lombok генерирует конструктор со всеми полями
@AllArgsConstructor
// @ToString - исключаем коллекцию applications из toString, чтобы избежать рекурсии
@ToString(exclude = "applications")
public class Blogger {

    // @Id - помечает поле как первичный ключ таблицы
    // @GeneratedValue - значение генерируется автоматически (IDENTITY = автоинкремент)
    /** Уникальный идентификатор блогера */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Никнейм блогера (уникальный, не может быть пустым) */
    @Column(nullable = false, unique = true)
    private String nickname;

    /** Платформа блогера: YouTube, Instagram, TikTok и т.д. */
    @Column(nullable = false)
    private String platform;

    /** Количество подписчиков блогера */
    @Column(nullable = false)
    private Integer followerCount;

    /** Краткое описание / биография блогера */
    @Column(length = 1000)
    private String bio;

    // @OneToMany - один блогер может иметь много откликов (Application)
    // mappedBy = "blogger" - означает, что поле "blogger" в классе Application владеет связью
    // cascade = ALL - все операции (сохранение, удаление) каскадируются на дочерние записи
    // orphanRemoval = true - если отклик убрать из списка, он удалится из БД
    /** Список откликов, которые оставил этот блогер */
    @OneToMany(mappedBy = "blogger", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Application> applications = new ArrayList<>();
}
