package com.example.desafioFinal.e2e;

import com.example.desafioFinal.dto.ClienteRequestDTO;
import com.example.desafioFinal.dto.ClienteResponseDTO;
import com.example.desafioFinal.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ClienteE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClienteRepository clienteRepository;

    @BeforeEach
    void cleanDatabase() {
        clienteRepository.deleteAll();
    }

    private ClienteRequestDTO novoCliente(String nome, String email) {
        ClienteRequestDTO dto = new ClienteRequestDTO();
        dto.setNome(nome);
        dto.setEmail(email);
        dto.setTelefone("11999999999");
        return dto;
    }

    @Test
    @DisplayName("E2E - Fluxo completo CRUD")
    void fluxoCompletoCrud() {
        ResponseEntity<ClienteResponseDTO> postResp = restTemplate.postForEntity(
                "/clientes", novoCliente("João Silva", "joao@email.com"), ClienteResponseDTO.class);

        assertThat(postResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(postResp.getBody()).isNotNull();
        Long id = postResp.getBody().getId();
        assertThat(id).isNotNull();

        ResponseEntity<ClienteResponseDTO> getResp = restTemplate.getForEntity(
                "/clientes/" + id, ClienteResponseDTO.class);
        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResp.getBody().getEmail()).isEqualTo("joao@email.com");

        ClienteRequestDTO updateDto = novoCliente("João Santos", "joao.santos@email.com");
        HttpEntity<ClienteRequestDTO> putRequest = new HttpEntity<>(updateDto);
        ResponseEntity<ClienteResponseDTO> putResp = restTemplate.exchange(
                "/clientes/" + id, HttpMethod.PUT, putRequest, ClienteResponseDTO.class);
        assertThat(putResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(putResp.getBody().getNome()).isEqualTo("João Santos");

        ResponseEntity<Void> deleteResp = restTemplate.exchange(
                "/clientes/" + id, HttpMethod.DELETE, null, Void.class);
        assertThat(deleteResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> getAfterDelete = restTemplate.getForEntity(
                "/clientes/" + id, String.class);
        assertThat(getAfterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("E2E - Listar todos retorna clientes persistidos")
    void listarTodos_deveRetornarClientesPersistidos() {
        restTemplate.postForEntity("/clientes", novoCliente("Maria", "maria@email.com"), ClienteResponseDTO.class);
        restTemplate.postForEntity("/clientes", novoCliente("Pedro", "pedro@email.com"), ClienteResponseDTO.class);

        ResponseEntity<ClienteResponseDTO[]> response = restTemplate.getForEntity(
                "/clientes", ClienteResponseDTO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    @DisplayName("E2E - Contar retorna total correto")
    void contar_deveRetornarTotalCorreto() {
        restTemplate.postForEntity("/clientes", novoCliente("A", "a@a.com"), ClienteResponseDTO.class);
        restTemplate.postForEntity("/clientes", novoCliente("B", "b@b.com"), ClienteResponseDTO.class);
        restTemplate.postForEntity("/clientes", novoCliente("C", "c@c.com"), ClienteResponseDTO.class);

        ResponseEntity<Long> response = restTemplate.getForEntity("/clientes/contar", Long.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(3L);
    }

    @Test
    @DisplayName("E2E - Buscar por nome retorna resultados parciais (containing, ignore case)")
    void buscarPorNome_deveRetornarResultadosParciais() {
        restTemplate.postForEntity("/clientes", novoCliente("João Silva", "j@email.com"), ClienteResponseDTO.class);
        restTemplate.postForEntity("/clientes", novoCliente("Joana Souza", "joana@email.com"), ClienteResponseDTO.class);
        restTemplate.postForEntity("/clientes", novoCliente("Maria", "m@email.com"), ClienteResponseDTO.class);

        ResponseEntity<ClienteResponseDTO[]> response = restTemplate.getForEntity(
                "/clientes/buscar?nome=jo", ClienteResponseDTO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    @DisplayName("E2E - Buscar ID inexistente retorna 404 com payload de erro")
    void buscarIdInexistente_deveRetornar404() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/clientes/9999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("não encontrado");
    }

    @Test
    @DisplayName("E2E - Deletar ID inexistente retorna 404")
    void deletarIdInexistente_deveRetornar404() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/clientes/9999", HttpMethod.DELETE, null, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
