package com.locaveic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Orçamento de locação. Guarda o parâmetro e a tarifa aplicados no momento da emissão (snapshot),
 * de modo que alterações posteriores não mudam o resultado já apresentado (RN-07).
 * O cliente é alcançado apenas por Orcamento -> Condutor -> Cliente.
 */
@Entity
@Table(name = "orcamento")
@Getter
@Setter
@NoArgsConstructor
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orcamento")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_condutor", nullable = false)
    private Condutor condutor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_filial_retirada", nullable = false)
    private Filial filialRetirada;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_filial_devolucao", nullable = false)
    private Filial filialDevolucao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_parametro_aplicado", nullable = false)
    private ParametroElegibilidade parametroAplicado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_tarifa_aplicada", nullable = false)
    private TarifaLocacao tarifaAplicada;

    @Column(name = "categoria_veiculo", nullable = false, length = 30)
    private String categoriaVeiculo;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fim", nullable = false)
    private LocalDate periodoFim;

    @Column(name = "historico_declarado", columnDefinition = "TEXT")
    private String historicoDeclarado;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado_elegibilidade", nullable = false, length = 20)
    private ResultadoElegibilidade resultadoElegibilidade;

    @Column(name = "exige_seguro_caucao", nullable = false)
    private boolean exigeSeguroCaucao = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOrcamento status = StatusOrcamento.PENDENTE;

    @Column(name = "valor_diaria_aplicada", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiariaAplicada;

    @Column(name = "valor_estimado", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorEstimado;

    @Column(name = "data_emissao", nullable = false)
    private LocalDateTime dataEmissao;

    @Column(name = "data_validade", nullable = false)
    private LocalDateTime dataValidade;
}
