package com.example.equipment_reservation_system.utils;

import org.hibernate.MappingException;
import org.springframework.beans.BeanUtils;

public class EntityUtil {
    private EntityUtil() {
    }

    public static <T> T toEntity(Object dto, Class<T> entityClass) {
        try {
            T entity = entityClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(dto, entity);
            return entity;
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to convert DTO to entity", ex
            );
        }
    }

    public static <T> T toDto(Object entity, Class<T> dtoClass) {
        try {
            T dto = dtoClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to convert entity to DTO", ex
            );
        }
    }
}
