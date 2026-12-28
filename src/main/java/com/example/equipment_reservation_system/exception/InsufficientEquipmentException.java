package com.example.equipment_reservation_system.exception;

public class InsufficientEquipmentException extends RuntimeException {

    public InsufficientEquipmentException(String message) {
        super(message);
    }
}
