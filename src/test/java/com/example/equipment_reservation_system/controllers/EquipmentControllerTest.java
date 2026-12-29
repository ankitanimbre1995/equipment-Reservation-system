package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.configurations.SecurityConfig;
import com.example.equipment_reservation_system.services.EquipmentService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipmentController.class)
@Import(SecurityConfig.class)
class EquipmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private EquipmentService equipmentService;

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnAvailableEquipment() throws Exception {

        when(equipmentService.getAvailablePools())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/equipment")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(equipmentService).getAvailablePools();
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void shouldAllowManagerToViewEquipment() throws Exception {

        when(equipmentService.getAvailablePools())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk());

        verify(equipmentService).getAvailablePools();
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(equipmentService);
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnEmptyListWhenNoEquipmentExists() throws Exception {

        when(equipmentService.getAvailablePools())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}


