package proyecto.cuidadomental.model.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import proyecto.cuidadomental.model.entity.Usuario;

@Repository
public interface UsuarioDAO extends JpaRepository<Usuario, Long> {

    
    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByResetToken(String resetToken);
}