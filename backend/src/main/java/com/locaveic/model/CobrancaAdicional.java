package com.locaveic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cobrança gerada a partir de divergência entre as vistorias. O valor fica nulo enquanto depender
 * de avaliação (avarias); a aprovação registra o usuário responsável e a data (RN-08).
 */
@Entity
@Table(name = "cobranca_adicional")
@Getter
@Setter
@NoArgsConstructor
public class CobrancaAdicional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cobranca")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_contrato", nullable = false)
    private Contrato contrato;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_vistoria", nullable = false)
    private Vistoria vistoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_divergencia", nullable = false, length = 30)
    private TipoDivergencia tipoDivergencia;

    @Column(precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_geracao", nullable = false)
    private LocalDateTime dataGeracao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusCobranca status;

    @ManyToOne
    @JoinColumn(name = "id_usuario_aprovacao")
    private Usuario usuarioAprovacao;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;
}
