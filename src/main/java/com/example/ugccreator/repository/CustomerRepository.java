package com.example.ugccreator.repository;

// ============================================
// REPOSITORY (РЕПОЗИТОРИЙ) - CustomerRepository
// ============================================
// Интерфейс для работы с таблицей "customers" в базе данных.
// Наследует JpaRepository — получаем все стандартные CRUD-операции бесплатно.

import com.example.ugccreator.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// @Repository - помечает интерфейс как компонент слоя доступа к данным
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // findBy + CompanyName + ContainingIgnoreCase → WHERE LOWER(company_name) LIKE LOWER('%value%')
    /** Поиск заказчиков по названию компании (без учёта регистра, частичное совпадение) */
    Page<Customer> findByCompanyNameContainingIgnoreCase(String companyName, Pageable pageable);

    /** Проверка существования заказчика с таким email (для валидации уникальности) */
    boolean existsByEmail(String email);
}
