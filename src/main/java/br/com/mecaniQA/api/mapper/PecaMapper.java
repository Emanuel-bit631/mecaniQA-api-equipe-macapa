package br.com.mecaniQA.api.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.api.dto.PecaRequestDTO;
import br.com.mecaniQA.api.dto.PecaResponseDTO;
import br.com.mecaniQA.api.model.Peca;

import java.time.LocalDateTime;

@Component
public class PecaMapper {

    public Peca toEntity(PecaRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Peca peca = new Peca();
        peca.setNome(dto.getNome());
        peca.setCodigoBarras(dto.getCodigoBarras());
        peca.setFornecedorMarca(dto.getFornecedorMarca());
        peca.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        peca.setPrecoCusto(dto.getPrecoCusto());
        peca.setPrecoVenda(dto.getPrecoVenda());
        peca.setCategoria(dto.getCategoria());
        peca.setTamanho(dto.getTamanho());
        peca.setCor(dto.getCor());
        peca.setDataCadastro(LocalDateTime.now());

        return peca;
    }

    public PecaResponseDTO toDTO(Peca entity) {
        if (entity == null) {
            return null;
        }

        PecaResponseDTO dto = new PecaResponseDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setCodigoBarras(entity.getCodigoBarras());
        dto.setFornecedorMarca(entity.getFornecedorMarca());
        dto.setQuantidadeEstoque(entity.getQuantidadeEstoque());
        dto.setPrecoCusto(entity.getPrecoCusto());
        dto.setPrecoVenda(entity.getPrecoVenda());
        dto.setDataCadastro(entity.getDataCadastro());
        dto.setDataUltimaAtualizacao(entity.getDataUltimaAtualizacao());
        dto.setCategoria(entity.getCategoria());
        dto.setTamanho(entity.getTamanho());
        dto.setCor(entity.getCor());
        dto.setValida(entity.isValida());

        return dto;
    }
}
