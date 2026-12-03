package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ItemPedidoDTO;
import br.com.mecaniQA.api.dto.OrdemServicoRequestDTO;
import br.com.mecaniQA.api.dto.OrdemServicoResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoEmUsoException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.OrdemServicoMapper;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.model.StatusOrdemServico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final ServicoRepository servicoRepository;
    private final PecaRepository pecaRepository;
    private final PedidoPecasRepository pedidoPecasRepository;
    private final OrdemServicoMapper ordemServicoMapper;

    public OrdemServicoService(
            OrdemServicoRepository ordemServicoRepository,
            ServicoRepository servicoRepository,
            PecaRepository pecaRepository,
            PedidoPecasRepository pedidoPecasRepository,
            OrdemServicoMapper ordemServicoMapper) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.servicoRepository = servicoRepository;
        this.pecaRepository = pecaRepository;
        this.pedidoPecasRepository = pedidoPecasRepository;
        this.ordemServicoMapper = ordemServicoMapper;
    }

    public List<OrdemServicoResponseDTO> listar() {
        return ordemServicoRepository.findAll()
                .stream()
                .map(ordemServicoMapper::toDTO)
                .toList();
    }

    public OrdemServicoResponseDTO buscarPorId(Long id) {
        return ordemServicoRepository.findById(id)
                .map(ordemServicoMapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de serviço não encontrada: " + id
                ));
    }

    @Transactional
    public OrdemServicoResponseDTO cadastrar(
            OrdemServicoRequestDTO dto) {

        OrdemServico ordem = paraEntidade(dto);

        OrdemServico salva = ordemServicoRepository.save(ordem);

        return ordemServicoMapper.toDTO(salva);
    }

    @Transactional
    public OrdemServicoResponseDTO atualizar(
            Long id, OrdemServicoRequestDTO dto) {

        OrdemServico existente = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de serviço não encontrada: " + id
                ));

        OrdemServico dados = paraEntidade(dto);

        existente.setCliente(dados.getCliente());
        existente.setVeiculo(dados.getVeiculo());
        existente.setStatus(dados.getStatus());
        existente.getServicos().clear();
        existente.getServicos().addAll(dados.getServicos());
        existente.getItensPeca().clear();
        existente.getItensPeca().addAll(dados.getItensPeca());

        OrdemServico salva = ordemServicoRepository.save(existente);

        return ordemServicoMapper.toDTO(salva);
    }

    @Transactional
    public OrdemServicoResponseDTO atualizarStatus(
            Long id, StatusOrdemServico status) {

        if (status == null) {
            throw new DadosInvalidosException(
                    "O status da ordem de serviço é obrigatório."
            );
        }

        OrdemServico ordem = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de serviço não encontrada: " + id
                ));

        ordem.setStatus(status);

        OrdemServico atualizada = ordemServicoRepository.save(ordem);

        return ordemServicoMapper.toDTO(atualizada);
    }

    @Transactional
    public void deletar(Long id) {
        if (!ordemServicoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(
                    "Ordem de serviço não encontrada: " + id
            );
        }

        if (pedidoPecasRepository.existsByOrdemServico_Id(id)) {
            throw new RecursoEmUsoException(
                    "Ordem de serviço possui pedidos de peças vinculados; "
                            + "não pode ser excluída. ID: " + id
            );
        }

        ordemServicoRepository.deleteById(id);
    }

    private OrdemServico paraEntidade(
            OrdemServicoRequestDTO dto) {

        if (dto == null) {
            throw new DadosInvalidosException(
                    "Os dados da ordem de serviço não foram informados."
            );
        }

        if (dto.getCliente() == null
                || dto.getCliente().trim().isEmpty()
                || dto.getVeiculo() == null
                || dto.getVeiculo().trim().isEmpty()) {

            throw new DadosInvalidosException(
                    "Cliente e veículo são obrigatórios."
            );
        }

        OrdemServico ordem = new OrdemServico();

        ordem.setCliente(dto.getCliente());
        ordem.setVeiculo(dto.getVeiculo());
        ordem.setStatus(
                dto.getStatus() == null
                        ? StatusOrdemServico.ABERTO
                        : dto.getStatus()
        );

        List<Servico> servicos = new ArrayList<>();

        if (dto.getServicosIds() != null) {
            for (Long servicoId : dto.getServicosIds()) {

                if (servicoId == null) {
                    throw new DadosInvalidosException(
                            "O ID do serviço é obrigatório."
                    );
                }

                Servico servico = servicoRepository
                        .findById(servicoId)
                        .orElseThrow(() ->
                                new RecursoNaoEncontradoException(
                                        "Serviço não encontrado: "
                                                + servicoId
                                )
                        );

                servicos.add(servico);
            }
        }

        ordem.setServicos(servicos);

        List<ItemPedido> itensPeca = new ArrayList<>();

        if (dto.getItensPeca() != null) {
            for (ItemPedidoDTO itemDTO : dto.getItensPeca()) {

                if (itemDTO == null
                        || itemDTO.getPecaId() == null
                        || itemDTO.getQuantidade() == null
                        || itemDTO.getQuantidade() <= 0) {

                    throw new DadosInvalidosException(
                            "Cada item deve informar uma peça e "
                                    + "uma quantidade maior que zero."
                    );
                }

                Peca peca = pecaRepository
                        .findById(itemDTO.getPecaId())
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

                itensPeca.add(
                        new ItemPedido(
                                peca,
                                itemDTO.getQuantidade(),
                                preco
                        )
                );
            }
        }

        ordem.setItensPeca(itensPeca);

        return ordem;
    }
}