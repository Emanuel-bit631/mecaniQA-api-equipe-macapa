package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.PecaRequestDTO;
import br.com.mecaniQA.api.dto.PecaResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoEmUsoException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository pecaRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final PedidoPecasRepository pedidoPecasRepository;
    private final PecaMapper pecaMapper;

    public PecaService(PecaRepository pecaRepository,
                       OrdemServicoRepository ordemServicoRepository,
                       PedidoPecasRepository pedidoPecasRepository,
                       PecaMapper pecaMapper) {
        this.pecaRepository = pecaRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.pedidoPecasRepository = pedidoPecasRepository;
        this.pecaMapper = pecaMapper;
    }

    public List<PecaResponseDTO> listarTodas(String codigoBarras) {
        List<Peca> pecas;

        if (codigoBarras != null && !codigoBarras.trim().isEmpty()) {
            pecas = pecaRepository
                    .findFirstByCodigoBarrasIgnoreCase(codigoBarras)
                    .map(List::of)
                    .orElseGet(List::of);
        } else {
            pecas = pecaRepository.findAll();
        }

        return pecas.stream()
                .map(pecaMapper::toDTO)
                .toList();
    }

    public PecaResponseDTO buscarPorId(Long id) {
        return pecaMapper.toDTO(buscarEntidade(id));
    }

    @Transactional
    public PecaResponseDTO cadastrar(PecaRequestDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException(
                    "Os dados da peça não foram informados."
            );
        }

        Peca peca = pecaMapper.toEntity(dto);

        if (!peca.isValida() || peca.getCategoria() == null) {
            throw new DadosInvalidosException(
                    "Dados inválidos para cadastrar a peça."
            );
        }

        return pecaMapper.toDTO(pecaRepository.save(peca));
    }

    @Transactional
    public PecaResponseDTO atualizar(Long id, PecaRequestDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException(
                    "Os dados da peça não foram informados."
            );
        }

        Peca atual = buscarEntidade(id);

        // Atualização parcial: só aplica os campos informados e válidos.
        if (dto.getNome() != null && !dto.getNome().trim().isEmpty()) {
            atual.setNome(dto.getNome());
        }
        if (dto.getPrecoCusto() != null && dto.getPrecoCusto() > 0) {
            atual.setPrecoCusto(dto.getPrecoCusto());
        }
        if (dto.getPrecoVenda() != null && dto.getPrecoVenda() > 0) {
            atual.setPrecoVenda(dto.getPrecoVenda());
        }
        if (dto.getQuantidadeEstoque() != null
                && dto.getQuantidadeEstoque() >= 0) {
            atual.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        }
        if (dto.getCodigoBarras() != null
                && !dto.getCodigoBarras().trim().isEmpty()) {
            atual.setCodigoBarras(dto.getCodigoBarras());
        }
        if (dto.getFornecedorMarca() != null
                && !dto.getFornecedorMarca().trim().isEmpty()) {
            atual.setFornecedorMarca(dto.getFornecedorMarca());
        }
        if (dto.getCategoria() != null) {
            atual.setCategoria(dto.getCategoria());
        }
        if (dto.getTamanho() != null) {
            atual.setTamanho(dto.getTamanho());
        }
        if (dto.getCor() != null) {
            atual.setCor(dto.getCor());
        }

        atual.setDataUltimaAtualizacao(LocalDateTime.now());

        return pecaMapper.toDTO(pecaRepository.save(atual));
    }

    @Transactional
    public void deletar(Long id) {
        if (!pecaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(
                    "Peça não encontrada para o ID informado: " + id
            );
        }

        if (ordemServicoRepository.existsByItensPeca_Peca_Id(id)
                || pedidoPecasRepository.existsByItens_Peca_Id(id)) {
            throw new RecursoEmUsoException(
                    "Peça vinculada a ordem de serviço ou pedido; "
                            + "não pode ser excluída. ID: " + id
            );
        }

        pecaRepository.deleteById(id);
    }

    private Peca buscarEntidade(Long id) {
        return pecaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Peça não encontrada para o ID informado: " + id
                ));
    }
}
