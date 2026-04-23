package com.example.ugccreator.entity;

// ============================================
// ENTITY (СУЩНОСТЬ) - Класс Customer (Заказчик)
// ============================================
// Представляет компанию или заказчика, который размещает
// рекламные кампании и ищет блогеров для сотрудничества.
// Связан с таблицей "customers" в базе данных.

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
@Table(name = "customers")
// @Data - Lombok генерирует геттеры, сеттеры, equals, hashCode, toString
@Data
// @NoArgsConstructor - Lombok генерирует конструктор без аргументов (требуется JPA)
@NoArgsConstructor
// @AllArgsConstructor - Lombok генерирует конструктор со всеми полями
@AllArgsConstructor
// @ToString - исключаем коллекцию campaigns из toString, чтобы избежать рекурсии
@ToString(exclude = "campaigns")
public class Customer {

    // @Id - помечает поле как первичный ключ таблицы
    // @GeneratedValue - значение генерируется автоматически (IDENTITY = автоинкремент)
    /** Уникальный идентификатор заказчика */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название компании заказчика */
    @Column(nullable = false)
    private String companyName;

    /** Email заказчика (уникальный) */
    @Column(nullable = false, unique = true)
    private String email;

    /** Описание компании или требований к сотрудничеству */
    @Column(length = 2000)
    private String description;

    // @OneToMany - один заказчик может иметь много рекламных кампаний
    // mappedBy = "customer" - поле "customer" в классе AdCampaign владеет связью
    // cascade = ALL - все операции каскадируются на дочерние кампании
    // orphanRemoval = true - удалённые из списка кампании удаляются из БД
    /** Список рекламных кампаний этого заказчика */
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AdCampaign> campaigns = new ArrayList<>();
}
