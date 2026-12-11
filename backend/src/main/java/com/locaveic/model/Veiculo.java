package com.locaveic.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Veículo da frota. A filial é a lotação atual e muda quando a devolução ocorre em outra unidade. */
@Entity
@Table(name = "veiculo")
@Getter
@Setter
@NoArgsConstructor
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_veiculo")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_filial", nullable = false)
    private Filial filial;

    @Column(nullable = false, length = 8, unique = true)
    private String placa;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Column(nullable = false, length = 30)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_disponibilidade", nullable = false, length = 20)
    private StatusDisponibilidade statusDisponibilidade = StatusDisponibilidade.DISPONIVEL;
}
