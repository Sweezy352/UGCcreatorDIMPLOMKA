package com.example.ugccreator.mapper;

// ============================================
// MAPPER (МАППЕР) - CustomerMapper
// ============================================
// Отвечает за преобразование между Entity Customer и DTO.

import com.example.ugccreator.dto.CustomerRequestDTO;
import com.example.ugccreator.dto.CustomerResponseDTO;
import com.example.ugccreator.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    // -----------------------------------------------
    // toEntity: RequestDTO → Entity
    // -----------------------------------------------
    /** Преобразует входящий DTO в сущность Customer для сохранения в БД */
    public Customer toEntity(CustomerRequestDTO dto) {
        Customer customer = new Customer();
        customer.setCompanyName(dto.getCompanyName());
        customer.setEmail(dto.getEmail());
        customer.setDescription(dto.getDescription());
        return customer;
    }

    // -----------------------------------------------
    // toResponseDTO: Entity → ResponseDTO
    // -----------------------------------------------
    /** Преобразует сущность Customer в DTO для отправки клиенту */
    public CustomerResponseDTO toResponseDTO(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .companyName(customer.getCompanyName())
                .email(customer.getEmail())
                .description(customer.getDescription())
                .build();
    }

    // -----------------------------------------------
    // updateEntity: RequestDTO → существующий Entity
    // -----------------------------------------------
    /** Обновляет поля существующей сущности Customer данными из DTO */
    public void updateEntity(Customer customer, CustomerRequestDTO dto) {
        customer.setCompanyName(dto.getCompanyName());
        customer.setEmail(dto.getEmail());
        customer.setDescription(dto.getDescription());
    }
}
