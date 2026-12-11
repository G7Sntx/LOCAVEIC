package com.locaveic.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Critérios de elegibilidade por categoria. Só há uma versão ativa por categoria; as antigas ficam no histórico. */
@Entity
@Table(name = "parametro_elegibilidade")
@Getter
@Setter
@NoArgsConstructor
public class ParametroElegibilidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parametro")
    private Long id;

    @Column(name = "categoria_cnh_exigida", nullable = false, length = 5)
    private String categoriaCnhExigida;

    @Column(name = "idade_minima", nullable = false)
    private int idadeMinima;

    @Column(name = "tempo_minimo_habilitacao_meses", nullable = false)
    private int tempoMinimoHabilitacaoMeses;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    @Column(name = "categoria_veiculo", nullable = false, length = 30)
    private String categoriaVeiculo;
}
