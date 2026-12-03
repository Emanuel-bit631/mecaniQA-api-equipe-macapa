
package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ServicoDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoEmUsoException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final OrdemServicoRepository ordemServicoRepository;

    public ServicoService(ServicoRepository servicoRepository,
                          OrdemServicoRepository ordemServicoRepository) {
        this.servicoRepository = servicoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
    }

    public List<ServicoDTO> listarTodos() {
        return servicoRepository.findAll()
                .stream()
                .map(this::paraDTO)
                .toList();
    }

    public ServicoDTO buscarPorId(Long id) {
        return servicoRepository.findById(id)
                .map(this::paraDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Serviço não encontrado para o ID informado: " + id
                ));
    }

    @Transactional
    public ServicoDTO cadastrar(ServicoDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException(
                    "Os dados do serviço não foram informados."
            );
        }

        Servico servico = paraEntidade(dto);

        if (!servico.isValido()) {
            throw new DadosInvalidosException(
                    "Dados inválidos para cadastrar serviço."
            );
        }

        return paraDTO(servicoRepository.save(servico));
    }

    @Transactional
    public ServicoDTO atualizar(Long id, ServicoDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException(
                    "Os dados do serviço não foram informados."
            );
        }

        Servico existente = servicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Serviço não encontrado para o ID informado: " + id
                ));

        if (dto.getNome() != null
                && !dto.getNome().trim().isEmpty()) {
            existente.setNome(dto.getNome());
        }

        if (dto.getTempoEstimadoMinutos() != null
                && dto.getTempoEstimadoMinutos() > 0) {
            existente.setTempoEstimadoMinutos(
                    dto.getTempoEstimadoMinutos()
            );
        }

        if (dto.getCustoTabelado() != null
                && dto.getCustoTabelado() > 0) {
            existente.setCustoTabelado(dto.getCustoTabelado());
        }

        if (!existente.isValido()) {
            throw new DadosInvalidosException(
                    "Dados inválidos para atualizar serviço."
            );
        }

        existente.setDataUltimaAtualizacao(LocalDateTime.now());

        return paraDTO(servicoRepository.save(existente));
    }

    @Transactional
    public void deletar(Long id) {
        if (!servicoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(
                    "Serviço não encontrado para o ID informado: " + id
            );
        }

        if (ordemServicoRepository.existsByServicos_Id(id)) {
            throw new RecursoEmUsoException(
                    "Serviço vinculado a ordem de serviço; "
                            + "não pode ser excluído. ID: " + id
            );
        }

        servicoRepository.deleteById(id);
    }

    private Servico paraEntidade(ServicoDTO dto) {
        Servico servico = new Servico();

        servico.setNome(dto.getNome());
        servico.setTempoEstimadoMinutos(
                dto.getTempoEstimadoMinutos()
        );
        servico.setCustoTabelado(dto.getCustoTabelado());

        return servico;
    }

    private ServicoDTO paraDTO(Servico servico) {
        ServicoDTO dto = new ServicoDTO();

        dto.setId(servico.getId());
        dto.setNome(servico.getNome());
        dto.setTempoEstimadoMinutos(
                servico.getTempoEstimadoMinutos()
        );
        dto.setCustoTabelado(servico.getCustoTabelado());
        dto.setDataCriacao(servico.getDataCriacao());
        dto.setDataUltimaAtualizacao(
                servico.getDataUltimaAtualizacao()
        );
        dto.setValido(servico.isValido());

        return dto;
    }
}
