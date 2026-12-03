package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ItemPedidoDTO;
import br.com.mecaniQA.api.dto.PedidoPecaRequestDTO;
import br.com.mecaniQA.api.dto.PedidoPecaResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PedidoPecaMapper;
import br.com.mecaniQA.api.model.ItemPedidoPecas;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.model.StatusPedido;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PedidoPecasService {

    private final PedidoPecasRepository pedidoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final PecaRepository pecaRepository;
    private final PedidoPecaMapper pedidoPecaMapper;

    public PedidoPecasService(
            PedidoPecasRepository pedidoRepository,
            OrdemServicoRepository ordemServicoRepository,
            PecaRepository pecaRepository,
            PedidoPecaMapper pedidoPecaMapper) {
        this.pedidoRepository = pedidoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.pecaRepository = pecaRepository;
        this.pedidoPecaMapper = pedidoPecaMapper;
    }

    public List<PedidoPecaResponseDTO> listar() {
        return pedidoRepository.findAll()
                .stream()
                .map(pedidoPecaMapper::toDTO)
                .toList();
    }

    public PedidoPecaResponseDTO buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .map(pedidoPecaMapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pedido de peças não encontrado: " + id
                ));
    }

    @Transactional
    public PedidoPecaResponseDTO cadastrar(PedidoPecaRequestDTO dto) {
        if (dto == null || dto.getOrdemServicoId() == null) {
            throw new DadosInvalidosException(
                    "O ID da ordem de serviço é obrigatório."
            );
        }

        OrdemServico ordemServico = ordemServicoRepository
                .findById(dto.getOrdemServicoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de serviço não encontrada: "
                                + dto.getOrdemServicoId()
                ));

        List<ItemPedidoPecas> itens = criarItens(dto.getItens());

        PedidoPecas pedido = new PedidoPecas();
        pedido.setOrdemServico(ordemServico);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.ORCANDO);
        pedido.setItens(itens);

        return pedidoPecaMapper.toDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoPecaResponseDTO adicionarItens(
            Long id, List<ItemPedidoDTO> novosItensDTO) {

        PedidoPecas pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pedido de peças não encontrado: " + id
                ));

        if (pedido.getStatus() != StatusPedido.ORCANDO) {
            throw new DadosInvalidosException(
                    "Não é possível adicionar itens a um pedido com status "
                            + pedido.getStatus()
            );
        }

        List<ItemPedidoPecas> novosItens = criarItens(novosItensDTO);
        pedido.adicionarItens(novosItens);

        PedidoPecas atualizado = pedidoRepository.save(pedido);

        return pedidoPecaMapper.toDTO(atualizado);
    }

    @Transactional
    public PedidoPecaResponseDTO atualizarStatus(
            Long id, StatusPedido status) {

        if (status == null) {
            throw new DadosInvalidosException(
                    "O novo status do pedido é obrigatório."
            );
        }

        PedidoPecas pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pedido de peças não encontrado: " + id
                ));

        pedido.setStatus(status);

        PedidoPecas atualizado = pedidoRepository.save(pedido);

        return pedidoPecaMapper.toDTO(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(
                    "Pedido de peças não encontrado: " + id
            );
        }

        pedidoRepository.deleteById(id);
    }

    private List<ItemPedidoPecas> criarItens(List<ItemPedidoDTO> itensDTO) {
        if (itensDTO == null || itensDTO.isEmpty()) {
            throw new DadosInvalidosException(
                    "Informe pelo menos um item de peça para o pedido."
            );
        }

        List<ItemPedidoPecas> itens = new ArrayList<>();

        for (ItemPedidoDTO itemDTO : itensDTO) {
            if (itemDTO == null
                    || itemDTO.getPecaId() == null
                    || itemDTO.getQuantidade() == null
                    || itemDTO.getQuantidade() <= 0) {

                throw new DadosInvalidosException(
                        "Cada item deve informar uma peça e uma quantidade "
                                + "maior que zero."
                );
            }

            Peca peca = pecaRepository.findById(itemDTO.getPecaId())
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Peça não encontrada: "
                                            + itemDTO.getPecaId()
                            )
                    );

            Double preco = itemDTO.getPrecoUnitario();

            if (preco == null || preco <= 0) {
                preco = peca.getPrecoVenda();
            }

            if (preco == null || preco <= 0) {
                throw new DadosInvalidosException(
                        "O preço unitário da peça é inválido."
                );
            }

            itens.add(new ItemPedidoPecas(
                    peca,
                    itemDTO.getQuantidade(),
                    preco
            ));
        }

        return itens;
    }
}