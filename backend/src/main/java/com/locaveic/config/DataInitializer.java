package com.locaveic.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.locaveic.model.*;
import com.locaveic.repository.*;

import lombok.RequiredArgsConstructor;

/**
 * Carga inicial de demonstração, executada somente quando não existe nenhum usuário.
 * Desative com LOCAVEIC_SEED=false e troque as senhas antes de qualquer uso real.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final FilialRepository filialRepository;
    private final VeiculoRepository veiculoRepository;
    private final TarifaRepository tarifaRepository;
    private final ParametroRepository parametroRepository;
    private final ClienteRepository clienteRepository;
    private final CondutorRepository condutorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${locaveic.seed.habilitado:true}")
    private boolean habilitado;

    @Override
    public void run(ApplicationArguments args) {
        if (!habilitado || usuarioRepository.count() > 0) {
            return;
        }
        Filial centro = filial("Filial Centro", "Av. Paulista, 1000", "São Paulo");
        Filial aeroporto = filial("Filial Aeroporto", "Rod. Hélio Smidt, s/n", "Guarulhos");

        usuario("Administrador", "admin", "admin123", PerfilUsuario.ADMINISTRADOR, null);
        usuario("Gestora Ana", "gestor", "gestor123", PerfilUsuario.GESTOR, centro);
        usuario("Atendente Carlos", "atendente", "atendente123", PerfilUsuario.ATENDENTE, centro);

        LocalDateTime agora = LocalDateTime.now();
        tarifa("ECONOMICO", "120.00", agora);
        tarifa("SUV", "220.00", agora);
        tarifa("EXECUTIVO", "350.00", agora);

        parametro("ECONOMICO", 21, 12, agora);
        parametro("SUV", 23, 24, agora);
        parametro("EXECUTIVO", 25, 36, agora);

        veiculo(centro, "ABC-1D23", "Fiat Argo", "ECONOMICO");
        veiculo(centro, "DEF-2E34", "Hyundai HB20", "ECONOMICO");
        veiculo(centro, "GHI-3F45", "Jeep Compass", "SUV");
        veiculo(aeroporto, "JKL-4G56", "Toyota Corolla Cross", "SUV");
        veiculo(aeroporto, "MNO-5H67", "BMW 320i", "EXECUTIVO");
        veiculo(aeroporto, "PQR-6I78", "Chevrolet Onix", "ECONOMICO");

        LocalDate hoje = LocalDate.now();
        Cliente maria = cliente("Maria Souza", "123.456.789-09", "(11) 91234-5678", "maria@example.com");
        condutor(maria, "Maria Souza", "B", hoje.plusYears(4), hoje.minusYears(11), hoje.minusYears(36));
        // Habilitação recente: elegível, mas classificado como maior risco (exige seguro ou caução)
        condutor(maria, "João Souza", "B", hoje.plusYears(4), hoje.minusMonths(40), hoje.minusYears(28));

        log.warn("Carga inicial criada. Usuários de demonstração: admin/admin123, gestor/gestor123, "
                + "atendente/atendente123. Troque as senhas antes de usar em produção.");
    }

    private Filial filial(String nome, String endereco, String cidade) {
        Filial f = new Filial();
        f.setNome(nome);
        f.setEndereco(endereco);
        f.setCidade(cidade);
        return filialRepository.save(f);
    }

    private void usuario(String nome, String login, String senha, PerfilUsuario perfil, Filial filial) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setLogin(login);
        u.setSenhaHash(passwordEncoder.encode(senha));
        u.setPerfil(perfil);
        u.setFilial(filial);
        usuarioRepository.save(u);
    }

    private void tarifa(String categoria, String valor, LocalDateTime agora) {
        TarifaLocacao t = new TarifaLocacao();
        t.setCategoriaVeiculo(categoria);
        t.setValorDiaria(new BigDecimal(valor));
        t.setVigenciaInicio(agora.minusDays(1));
        t.setVigenciaFim(agora.plusYears(3));
        tarifaRepository.save(t);
    }

    private void parametro(String categoria, int idadeMinima, int tempoMinimoMeses, LocalDateTime agora) {
        ParametroElegibilidade p = new ParametroElegibilidade();
        p.setCategoriaVeiculo(categoria);
        p.setCategoriaCnhExigida("B");
        p.setIdadeMinima(idadeMinima);
        p.setTempoMinimoHabilitacaoMeses(tempoMinimoMeses);
        p.setAtivo(true);
        p.setDataAtualizacao(agora);
        parametroRepository.save(p);
    }

    private void veiculo(Filial filial, String placa, String modelo, String categoria) {
        Veiculo v = new Veiculo();
        v.setFilial(filial);
        v.setPlaca(placa);
        v.setModelo(modelo);
        v.setCategoria(categoria);
        v.setStatusDisponibilidade(StatusDisponibilidade.DISPONIVEL);
        veiculoRepository.save(v);
    }

    private Cliente cliente(String nome, String documento, String telefone, String email) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setDocumento(documento);
        c.setTelefone(telefone);
        c.setEmail(email);
        return clienteRepository.save(c);
    }

    private void condutor(Cliente cliente, String nome, String categoria, LocalDate validade,
                          LocalDate primeiraHabilitacao, LocalDate nascimento) {
        Condutor c = new Condutor();
        c.setCliente(cliente);
        c.setNome(nome);
        c.setCategoriaCnh(categoria);
        c.setNumeroRegistroCnh("0" + Math.abs(nome.hashCode() % 1_000_000_000));
        c.setDataValidadeCnh(validade);
        c.setDataPrimeiraHabilitacao(primeiraHabilitacao);
        c.setDataNascimento(nascimento);
        condutorRepository.save(c);
    }
}
