package com.example.ugccreator.service;

// ============================================
// SERVICE (СЕРВИС) - CustomerService
// ============================================
// Содержит бизнес-логику для работы с заказчиками.

import com.example.ugccreator.dto.CustomerRequestDTO;
import com.example.ugccreator.dto.CustomerResponseDTO;
import com.example.ugccreator.entity.Customer;
import com.example.ugccreator.mapper.CustomerMapper;
import com.example.ugccreator.repository.CustomerRepository;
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
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    /** Возвращает страницу всех заказчиков */
    public Page<CustomerResponseDTO> findAll(Pageable pageable) {
        log.info("Получение списка заказчиков, страница: {}", pageable.getPageNumber());
        return customerRepository.findAll(pageable).map(customerMapper::toResponseDTO);
    }

    /** Возвращает заказчика по ID */
    public CustomerResponseDTO findById(Long id) {
        log.info("Поиск заказчика по ID: {}", id);
        return customerMapper.toResponseDTO(getEntityById(id));
    }

    /** Поиск заказчиков по названию компании (частичное совпадение) */
    public Page<CustomerResponseDTO> findByCompanyName(String companyName, Pageable pageable) {
        log.info("Поиск заказчиков по названию компании: {}", companyName);
        return customerRepository.findByCompanyNameContainingIgnoreCase(companyName, pageable)
                .map(customerMapper::toResponseDTO);
    }

    /** Создаёт нового заказчика. Проверяет уникальность email */
    @Transactional
    public CustomerResponseDTO create(CustomerRequestDTO dto) {
        log.info("Создание заказчика с email: {}", dto.getEmail());
        // Бизнес-правило: email должен быть уникальным
        if (customerRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Заказчик с email '" + dto.getEmail() + "' уже существует");
        }
        Customer customer = customerMapper.toEntity(dto);
        Customer saved = customerRepository.save(customer);
        log.info("Заказчик создан с ID: {}", saved.getId());
        return customerMapper.toResponseDTO(saved);
    }

    /** Обновляет данные заказчика по ID */
    @Transactional
    public CustomerResponseDTO update(Long id, CustomerRequestDTO dto) {
        log.info("Обновление заказчика с ID: {}", id);
        Customer customer = getEntityById(id);
        // Проверяем уникальность email только если он изменился
        if (!customer.getEmail().equals(dto.getEmail()) && customerRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Заказчик с email '" + dto.getEmail() + "' уже существует");
        }
        customerMapper.updateEntity(customer, dto);
        return customerMapper.toResponseDTO(customerRepository.save(customer));
    }

    /** Удаляет заказчика по ID */
    @Transactional
    public void delete(Long id) {
        log.info("Удаление заказчика с ID: {}", id);
        getEntityById(id);
        customerRepository.deleteById(id);
    }

    /** Возвращает Entity Customer по ID или выбрасывает исключение */
    public Customer getEntityById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказчик с ID " + id + " не найден"));
    }
}
