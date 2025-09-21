package proyecto.cuidadomental.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    @Column(name = "nombre_completo", length = 40, nullable = false)
    private String nombreCompleto;

    @NotEmpty
    private String telefono;

    @NotNull
    @Column(unique = true, nullable = false)
    private String correo;


    @NotEmpty(message = "La clave no puede estar vacía")
    private String clave;


    @Column(name = "reset_token")
    private String resetToken;

   
    @Column(name = "token_expira")
    private LocalDateTime tokenExpira;

    public Usuario() {
    }

    public Usuario(String clave, String correo, Long id, String nombreCompleto, String resetToken, String telefono, LocalDateTime tokenExpira) {
        this.clave = clave;
        this.correo = correo;
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.resetToken = resetToken;
        this.telefono = telefono;
        this.tokenExpira = tokenExpira;
    }

    

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public LocalDateTime getTokenExpira() {
        return tokenExpira;
    }

    public void setTokenExpira(LocalDateTime tokenExpira) {
        this.tokenExpira = tokenExpira;
    }

    
    
}
