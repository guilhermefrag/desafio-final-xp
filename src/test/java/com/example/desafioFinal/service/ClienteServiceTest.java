package com.example.desafioFinal.service;

import com.example.desafioFinal.dto.ClienteRequestDTO;
import com.example.desafioFinal.dto.ClienteResponseDTO;
import com.example.desafioFinal.exception.ResourceNotFoundException;
import com.example.desafioFinal.model.Cliente;
import com.example.desafioFinal.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;
    private ClienteRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        cliente = Cliente.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@email.com")
                .telefone("11999999999")
                .build();

        requestDTO = new ClienteRequestDTO();
        requestDTO.setNome("João Silva");
        requestDTO.setEmail("joao@email.com");
        requestDTO.setTelefone("11999999999");
    }

    @Test
    @DisplayName("Deve listar todos os clientes")
    void listarTodos_deveRetornarListaDeClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));

        List<ClienteResponseDTO> result = clienteService.listarTodos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNome()).isEqualTo("João Silva");
        verify(clienteRepository).findAll();
    }

    @Test
    @DisplayName("Deve buscar cliente por ID quando existe")
    void buscarPorId_quandoExiste_deveRetornarCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteResponseDTO result = clienteService.buscarPorId(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("joao@email.com");
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar por ID inexistente")
    void buscarPorId_quandoNaoExiste_deveLancarExcecao() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Deve buscar clientes por nome (contendo, ignore case)")
    void buscarPorNome_deveRetornarClientes() {
        when(clienteRepository.findByNomeContainingIgnoreCase("jo")).thenReturn(List.of(cliente));

        List<ClienteResponseDTO> result = clienteService.buscarPorNome("jo");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNome()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Deve contar total de clientes")
    void contarClientes_deveRetornarTotal() {
        when(clienteRepository.count()).thenReturn(5L);

        long total = clienteService.contarClientes();

        assertThat(total).isEqualTo(5L);
    }

    @Test
    @DisplayName("Deve criar novo cliente")
    void criar_deveSalvarERetornarCliente() {
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        ClienteResponseDTO result = clienteService.criar(requestDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNome()).isEqualTo("João Silva");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Deve atualizar cliente existente")
    void atualizar_quandoExiste_deveAtualizar() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        requestDTO.setNome("João Santos");
        ClienteResponseDTO result = clienteService.atualizar(1L, requestDTO);

        assertThat(result).isNotNull();
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar cliente inexistente")
    void atualizar_quandoNaoExiste_deveLancarExcecao() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.atualizar(99L, requestDTO))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve deletar cliente existente")
    void deletar_quandoExiste_deveDeletar() {
        when(clienteRepository.existsById(1L)).thenReturn(true);

        clienteService.deletar(1L);

        verify(clienteRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar cliente inexistente")
    void deletar_quandoNaoExiste_deveLancarExcecao() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> clienteService.deletar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).deleteById(anyLong());
    }
}
