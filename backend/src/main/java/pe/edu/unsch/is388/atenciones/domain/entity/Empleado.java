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
 * Rol de empleado (MEDICO o ADMIN). Se diferencia del paciente por el
 * atributo {@code rol}, tal como indica el modelo de datos.
 */
@Entity
@Table(name = "empleado", uniqueConstraints = {
        @UniqueConstraint(name = "uk_empleado_persona", columnNames = "persona_id"),
        @UniqueConstraint(name = "uk_empleado_codigo", columnNames = "codigo_empleado"),
        @UniqueConstraint(name = "uk_empleado_colegiatura", columnNames = "codigo_colegiatura")
})
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_empleado_persona"))
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private RolSistema rol;

    @Column(name = "codigo_empleado", nullable = false, length = 20)
    private String codigoEmpleado;

    @Column(length = 80)
    private String cargo;

    @Column(name = "codigo_colegiatura", length = 20)
    private String codigoColegiatura;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoRegistro estado = EstadoRegistro.ACTIVO;

    public Empleado() {
    }

    public Empleado(Persona persona, RolSistema rol, String codigoEmpleado) {
        this.persona = persona;
        this.rol = rol;
        this.codigoEmpleado = codigoEmpleado;
    }

    public boolean estaActivo() {
        return estado == EstadoRegistro.ACTIVO;
    }

    public boolean esMedico() {
        return rol == RolSistema.MEDICO;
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

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public void setCodigoEmpleado(String codigoEmpleado) {
        this.codigoEmpleado = codigoEmpleado;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getCodigoColegiatura() {
        return codigoColegiatura;
    }

    public void setCodigoColegiatura(String codigoColegiatura) {
        this.codigoColegiatura = codigoColegiatura;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public EstadoRegistro getEstado() {
        return estado;
    }

    public void setEstado(EstadoRegistro estado) {
        this.estado = estado;
    }
}
