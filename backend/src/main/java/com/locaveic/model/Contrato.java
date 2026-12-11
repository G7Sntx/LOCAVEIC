package com.locaveic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Contrato gerado a partir de um único orçamento aprovado. A data de retirada só existe após a vistoria de retirada. */
@Entity
@Table(name = "contrato")
@Getter
@Setter
@NoArgsConstructor
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contrato")
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_orcamento", nullable = false, unique = true)
    private Orcamento orcamento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_veiculo", nullable = false)
    private Veiculo veiculo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_filial_retirada", nullable = false)
    private Filial filialRetirada;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_filial_devolucao", nullable = false)
    private Filial filialDevolucao;

    /** Nulo até a vistoria de retirada. */
    @Column(name = "data_retirada")
    private LocalDateTime dataRetirada;

    @Column(name = "data_devolucao_prevista", nullable = false)
    private LocalDateTime dataDevolucaoPrevista;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusContrato status = StatusContrato.ATIVO;
}
