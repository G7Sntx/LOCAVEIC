package com.locaveic.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Registro imutável: depois de salva, a vistoria não é editada nem excluída (RN-05 / Confiabilidade.NF-03). */
@Entity
@Immutable
@Table(name = "vistoria")
@Getter
@Setter
@NoArgsConstructor
public class Vistoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vistoria")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_contrato", nullable = false)
    private Contrato contrato;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoVistoria tipo;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private int quilometragem;

    @Column(name = "nivel_combustivel", nullable = false, length = 10)
    private NivelCombustivel nivelCombustivel;

    @Column(name = "observacoes_avarias", columnDefinition = "TEXT")
    private String observacoesAvarias;

    /** Preenchida somente nas vistorias de devolução. */
    @ManyToOne
    @JoinColumn(name = "id_filial_devolucao_efetiva")
    private Filial filialDevolucaoEfetiva;
}
