package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.ItemPedidoDTO;
import br.com.mecaniQA.api.dto.PedidoPecaRequestDTO;
import br.com.mecaniQA.api.dto.PedidoPecaResponseDTO;
import br.com.mecaniQA.api.dto.PedidoPecaStatusDTO;
import br.com.mecaniQA.api.model.StatusPedido;
import br.com.mecaniQA.api.service.PedidoPecasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos-pecas")
public class PedidoPecaController {

    private final PedidoPecasService pedidoPecasService;

    public PedidoPecaController(
            PedidoPecasService pedidoPecasService) {
        this.pedidoPecasService = pedidoPecasService;
    }

    @PostMapping
    public ResponseEntity<PedidoPecaResponseDTO> criar(
            @RequestBody PedidoPecaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoPecasService.cadastrar(dto));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<PedidoPecaResponseDTO> adicionarItens(
            @PathVariable Long id,
            @RequestBody List<ItemPedidoDTO> novosItensDTO) {
        return ResponseEntity.ok(
                pedidoPecasService.adicionarItens(id, novosItensDTO)
        );
    }

    @GetMapping
    public ResponseEntity<List<PedidoPecaResponseDTO>> listar() {
        return ResponseEntity.ok(pedidoPecasService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoPecaResponseDTO> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(pedidoPecasService.buscarPorId(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoPecaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestBody PedidoPecaStatusDTO statusDTO) {
        StatusPedido status = statusDTO == null
                ? null
                : statusDTO.getStatus();

        return ResponseEntity.ok(
                pedidoPecasService.atualizarStatus(id, status)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pedidoPecasService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
