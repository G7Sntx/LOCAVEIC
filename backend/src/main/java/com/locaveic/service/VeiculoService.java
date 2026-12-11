package com.locaveic.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.VeiculoRequest;
import com.locaveic.dto.VeiculoResponse;
import com.locaveic.exception.ConflitoException;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.StatusDisponibilidade;
import com.locaveic.model.Veiculo;
import com.locaveic.repository.VeiculoRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final FilialService filialService;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar(Long filialId, StatusDisponibilidade status, String categoria) {
        Specification<Veiculo> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (filialId != null) {
                filtros.add(cb.equal(root.get("filial").get("id"), filialId));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("statusDisponibilidade"), status));
            }
            if (categoria != null && !categoria.isBlank()) {
                filtros.add(cb.equal(cb.upper(root.get("categoria")), categoria.trim().toUpperCase(Locale.ROOT)));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return veiculoRepository.findAll(spec, Sort.by("placa")).stream().map(mapeador::veiculo).toList();
    }

    /** Veículos que podem ser contratados na categoria e no período informados (RN-03 e RN-04). */
    @Transactional(readOnly = true)
    public List<VeiculoResponse> disponiveis(String categoria, LocalDate inicio, LocalDate fim, Long filialId) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("O período final não pode ser anterior ao inicial.");
        }
        String cat = categoria.trim().toUpperCase(Locale.ROOT);
        List<Veiculo> veiculos = filialId == null
                ? veiculoRepository.disponiveis(cat, inicio, fim)
                : veiculoRepository.disponiveisNaFilial(cat, filialId, inicio, fim);
        return veiculos.stream().map(mapeador::veiculo).toList();
    }

    public VeiculoResponse criar(VeiculoRequest r) {
        String placa = normalizarPlaca(r.placa());
        if (veiculoRepository.existsByPlaca(placa)) {
            throw new ConflitoException("Já existe um veículo cadastrado com a placa " + placa + ".");
        }
        Veiculo v = new Veiculo();
        v.setPlaca(placa);
        v.setStatusDisponibilidade(StatusDisponibilidade.DISPONIVEL);
        preencher(v, r);
        return mapeador.veiculo(veiculoRepository.save(v));
    }

    public VeiculoResponse atualizar(Long id, VeiculoRequest r) {
        Veiculo v = buscar(id);
        String placa = normalizarPlaca(r.placa());
        if (veiculoRepository.existsByPlacaAndIdNot(placa, id)) {
            throw new ConflitoException("Já existe um veículo cadastrado com a placa " + placa + ".");
        }
        if (v.getStatusDisponibilidade() == StatusDisponibilidade.ALUGADO && !v.getFilial().getId().equals(r.filialId())) {
            throw new RegraNegocioException("Não é possível mudar a filial de um veículo alugado.");
        }
        v.setPlaca(placa);
        preencher(v, r);
        return mapeador.veiculo(veiculoRepository.save(v));
    }

    /** Conclui a manutenção e devolve o veículo à disponibilidade (RF-05 de Frota e Filiais). */
    public VeiculoResponse concluirManutencao(Long id) {
        Veiculo v = buscar(id);
        if (v.getStatusDisponibilidade() != StatusDisponibilidade.EM_MANUTENCAO) {
            throw new RegraNegocioException("O veículo " + v.getPlaca() + " não está em manutenção.");
        }
        v.setStatusDisponibilidade(StatusDisponibilidade.DISPONIVEL);
        return mapeador.veiculo(veiculoRepository.save(v));
    }

    public Veiculo buscar(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado."));
    }

    private void preencher(Veiculo v, VeiculoRequest r) {
        v.setFilial(filialService.buscarAtiva(r.filialId()));
        v.setModelo(r.modelo().trim());
        v.setCategoria(r.categoria().trim().toUpperCase(Locale.ROOT));
    }

    private String normalizarPlaca(String placa) {
        String p = placa.trim().toUpperCase(Locale.ROOT);
        if (!p.matches("^[A-Z]{3}-?\\d[A-Z0-9]\\d{2}$")) {
            throw new RegraNegocioException("Placa inválida. Use o formato ABC-1234 ou ABC1D23.");
        }
        return p;
    }
}
