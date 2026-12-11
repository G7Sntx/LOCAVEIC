package com.locaveic.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Pessoa habilitada a dirigir, vinculada a um cliente. A idade nunca é armazenada: é calculada na avaliação. */
@Entity
@Table(name = "condutor")
@Getter
@Setter
@NoArgsConstructor
public class Condutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_condutor")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(name = "categoria_cnh", nullable = false, length = 5)
    private String categoriaCnh;

    @Column(name = "numero_registro_cnh", nullable = false, length = 20)
    private String numeroRegistroCnh;

    @Column(name = "data_validade_cnh", nullable = false)
    private LocalDate dataValidadeCnh;

    @Column(name = "data_primeira_habilitacao", nullable = false)
    private LocalDate dataPrimeiraHabilitacao;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;
}
