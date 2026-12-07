package pe.edu.unsch.is388.atenciones.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;

import java.time.LocalDate;

/**
 * Rol de paciente. Se enlaza uno a uno con {@link Persona} y conserva el rol
 * explicito que exige el modelo de datos de la guia.
 */
@Entity
@Table(name = "paciente", uniqueConstraints = {
        @UniqueConstraint(name = "uk_paciente_persona", columnNames = "persona_id"),
        @UniqueConstraint(name = "uk_paciente_historia", columnNames = "numero_historia_clinica")
})
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_paciente_persona"))
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private RolSistema rol = RolSistema.PACIENTE;

    @Column(name = "numero_historia_clinica", nullable = false, length = 20)
    private String numeroHistoriaClinica;

    @Column(name = "grupo_sanguineo", length = 5)
    private String grupoSanguineo;

    @Column(length = 200)
    private String alergias;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoRegistro estado = EstadoRegistro.ACTIVO;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    public Paciente() {
    }

    public Paciente(Persona persona, String numeroHistoriaClinica) {
        this.persona = persona;
        this.numeroHistoriaClinica = numeroHistoriaClinica;
    }

    public boolean estaActivo() {
        return estado == EstadoRegistro.ACTIVO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public RolSistema getRol() {
        return rol;
    }

    public void setRol(RolSistema rol) {
        this.rol = rol;
    }

    public String getNumeroHistoriaClinica() {
        return numeroHistoriaClinica;
    }

    public void setNumeroHistoriaClinica(String numeroHistoriaClinica) {
        this.numeroHistoriaClinica = numeroHistoriaClinica;
    }

    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }

    public void setGrupoSanguineo(String grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public EstadoRegistro getEstado() {
        return estado;
    }

    public void setEstado(EstadoRegistro estado) {
        this.estado = estado;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
