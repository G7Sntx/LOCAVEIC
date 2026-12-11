package com.locaveic.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.FilialRequest;
import com.locaveic.dto.FilialResponse;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.Filial;
import com.locaveic.repository.FilialRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FilialService {

    private final FilialRepository filialRepository;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<FilialResponse> listar(boolean apenasAtivas) {
        List<Filial> filiais = apenasAtivas ? filialRepository.findByAtivoTrueOrderByNome()
                : filialRepository.findAllByOrderByNome();
        return filiais.stream().map(mapeador::filial).toList();
    }

    public FilialResponse criar(FilialRequest r) {
        Filial f = new Filial();
        preencher(f, r);
        return mapeador.filial(filialRepository.save(f));
    }

    public FilialResponse atualizar(Long id, FilialRequest r) {
        Filial f = buscar(id);
        preencher(f, r);
        return mapeador.filial(filialRepository.save(f));
    }

    /** Desativar preserva o histórico; a filial deixa apenas de ser selecionável em novas operações. */
    public FilialResponse definirAtivo(Long id, boolean ativo) {
        Filial f = buscar(id);
        f.setAtivo(ativo);
        return mapeador.filial(filialRepository.save(f));
    }

    public Filial buscar(Long id) {
        return filialRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Filial não encontrada."));
    }

    /** Filial que pode receber novas retiradas e devoluções. */
    public Filial buscarAtiva(Long id) {
        Filial f = buscar(id);
        if (!f.isAtivo()) {
            throw new RegraNegocioException("A filial " + f.getNome() + " está desativada e não pode ser selecionada.");
        }
        return f;
    }

    private void preencher(Filial f, FilialRequest r) {
        f.setNome(r.nome().trim());
        f.setEndereco(r.endereco().trim());
        f.setCidade(r.cidade().trim());
    }
}
