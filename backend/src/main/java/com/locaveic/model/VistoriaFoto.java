package com.locaveic.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Immutable
@Table(name = "vistoria_foto")
@Getter
@Setter
@NoArgsConstructor
public class VistoriaFoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_foto")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_vistoria", nullable = false)
    private Vistoria vistoria;

    @Column(name = "url_arquivo", nullable = false, length = 255)
    private String urlArquivo;

    @Column(name = "data_upload", nullable = false)
    private LocalDateTime dataUpload;
}
