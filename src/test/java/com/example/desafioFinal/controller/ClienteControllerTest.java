package com.example.desafioFinal.controller;

import com.example.desafioFinal.dto.ClienteRequestDTO;
import com.example.desafioFinal.dto.ClienteResponseDTO;
import com.example.desafioFinal.exception.ResourceNotFoundException;
import com.example.desafioFinal.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    private ClienteResponseDTO buildResponse() {
        return ClienteResponseDTO.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@email.com")
                .telefone("11999999999")
                .build();
    }

    @Test
    @DisplayName("GET /clientes deve retornar 200 e lista")
    void listarTodos_deveRetornar200() throws Exception {
        when(clienteService.listarTodos()).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("João Silva"));
    }

    @Test
    @DisplayName("GET /clientes/{id} deve retornar 200 quando existe")
    void buscarPorId_existente_deveRetornar200() throws Exception {
        when(clienteService.buscarPorId(1L)).thenReturn(buildResponse());

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }

    @Test
    @DisplayName("GET /clientes/{id} deve retornar 404 quando não existe")
    void buscarPorId_inexistente_deveRetornar404() throws Exception {
        when(clienteService.buscarPorId(99L))
                .thenThrow(new ResourceNotFoundException("Cliente não encontrado com id: 99"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /clientes/buscar deve retornar clientes por nome")
    void buscarPorNome_deveRetornar200() throws Exception {
        when(clienteService.buscarPorNome("jo")).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/clientes/buscar").param("nome", "jo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("João Silva"));
    }

    @Test
    @DisplayName("GET /clientes/contar deve retornar total")
    void contar_deveRetornar200() throws Exception {
        when(clienteService.contarClientes()).thenReturn(7L);

        mockMvc.perform(get("/clientes/contar"))
                .andExpect(status().isOk())
                .andExpect(content().string("7"));
    }

    @Test
    @DisplayName("POST /clientes deve criar e retornar 201")
    void criar_deveRetornar201() throws Exception {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome("João Silva");
        request.setEmail("joao@email.com");
        request.setTelefone("11999999999");

        when(clienteService.criar(any(ClienteRequestDTO.class))).thenReturn(buildResponse());

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("PUT /clientes/{id} deve atualizar e retornar 200")
    void atualizar_deveRetornar200() throws Exception {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome("João Santos");
        request.setEmail("joao.santos@email.com");
        request.setTelefone("11977777777");

        when(clienteService.atualizar(eq(1L), any(ClienteRequestDTO.class))).thenReturn(buildResponse());

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE /clientes/{id} deve retornar 204")
    void deletar_deveRetornar204() throws Exception {
        doNothing().when(clienteService).deletar(1L);

        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService).deletar(1L);
    }
}
