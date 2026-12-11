package com.locaveic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tarifa_locacao")
@Getter
@Setter
@NoArgsConstructor
public class TarifaLocacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarifa")
    private Long id;

    @Column(name = "categoria_veiculo", nullable = false, length = 30)
    private String categoriaVeiculo;

    @Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDiaria;

    @Column(name = "vigencia_inicio", nullable = false)
    private LocalDateTime vigenciaInicio;

    @Column(name = "vigencia_fim", nullable = false)
    private LocalDateTime vigenciaFim;

    @Column(nullable = false)
    private boolean ativo = true;
}
