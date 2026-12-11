package com.locaveic.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.ClienteRequest;
import com.locaveic.dto.ClienteResponse;
import com.locaveic.dto.CondutorRequest;
import com.locaveic.dto.CondutorResponse;
import com.locaveic.exception.ConflitoException;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.Cliente;
import com.locaveic.model.Condutor;
import com.locaveic.repository.ClienteRepository;
import com.locaveic.repository.CondutorRepository;
import com.locaveic.service.regra.CategoriaCnh;

import lombok.RequiredArgsConstructor;

/** Clientes e condutores (blocos Clientes e Condutores.RF-01 a RF-03). */
@Service
@RequiredArgsConstructor
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final CondutorRepository condutorRepository;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String busca) {
        List<Cliente> clientes = (busca == null || busca.isBlank())
                ? clienteRepository.findAllByOrderByNome()
                : clienteRepository.findByNomeContainingIgnoreCaseOrDocumentoContainingOrderByNome(busca.trim(), busca.trim());
        return clientes.stream().map(mapeador::cliente).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obter(Long id) {
        return mapeador.cliente(buscarCliente(id));
    }

    public ClienteResponse criar(ClienteRequest r) {
        String documento = r.documento().trim();
        if (clienteRepository.existsByDocumento(documento)) {
            throw new ConflitoException("Já existe um cliente cadastrado com o documento " + documento + ".");
        }
        Cliente c = new Cliente();
        preencher(c, r, documento);
        return mapeador.cliente(clienteRepository.save(c));
    }

    public ClienteResponse atualizar(Long id, ClienteRequest r) {
        Cliente c = buscarCliente(id);
        String documento = r.documento().trim();
        if (clienteRepository.existsByDocumentoAndIdNot(documento, id)) {
            throw new ConflitoException("Já existe um cliente cadastrado com o documento " + documento + ".");
        }
        preencher(c, r, documento);
        return mapeador.cliente(clienteRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<CondutorResponse> listarCondutores(Long clienteId) {
        List<Condutor> condutores = clienteId == null ? condutorRepository.findAllByOrderByNome()
                : condutorRepository.findByClienteIdOrderByNome(clienteId);
        return condutores.stream().map(mapeador::condutor).toList();
    }

    public CondutorResponse criarCondutor(CondutorRequest r) {
        Condutor c = new Condutor();
        preencherCondutor(c, r);
        return mapeador.condutor(condutorRepository.save(c));
    }

    public CondutorResponse atualizarCondutor(Long id, CondutorRequest r) {
        Condutor c = condutorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Condutor não encontrado."));
        preencherCondutor(c, r);
        return mapeador.condutor(condutorRepository.save(c));
    }

    private Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }

    private void preencher(Cliente c, ClienteRequest r, String documento) {
        c.setNome(r.nome().trim());
        c.setDocumento(documento);
        c.setTelefone(r.telefone().trim());
        c.setEmail(r.email() == null || r.email().isBlank() ? null : r.email().trim());
    }

    private void preencherCondutor(Condutor c, CondutorRequest r) {
        if (!CategoriaCnh.valida(r.categoriaCnh())) {
            throw new RegraNegocioException("Categoria da CNH inválida. Use A, B, C, D, E ou combinações como AB.");
        }
        if (r.dataNascimento().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data de nascimento não pode ser futura.");
        }
        if (r.dataPrimeiraHabilitacao().isBefore(r.dataNascimento())) {
            throw new RegraNegocioException("A data da primeira habilitação não pode ser anterior ao nascimento.");
        }
        if (r.dataPrimeiraHabilitacao().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data da primeira habilitação não pode ser futura.");
        }
        c.setCliente(buscarCliente(r.clienteId()));
        c.setNome(r.nome().trim());
        c.setCategoriaCnh(CategoriaCnh.normalizar(r.categoriaCnh()));
        c.setNumeroRegistroCnh(r.numeroRegistroCnh().trim());
        c.setDataValidadeCnh(r.dataValidadeCnh());
        c.setDataPrimeiraHabilitacao(r.dataPrimeiraHabilitacao());
        c.setDataNascimento(r.dataNascimento());
    }
}
