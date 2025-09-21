package proyecto.cuidadomental.model.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import proyecto.cuidadomental.model.dao.UsuarioDAO;
import proyecto.cuidadomental.model.entity.Usuario;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioDAO usuarioDAO;

    // Guardar usuario (clave en texto plano)
    public Usuario guardarUsuario(Usuario u) {
        if (u.getClave() != null && !u.getClave().isEmpty()) {
            u.setClave(u.getClave());
        }
        return usuarioDAO.save(u);
    }

    // Autenticación simple (texto plano)
    public boolean autenticarUsuario(String correo, String claveSinEncriptar) {
        Optional<Usuario> opt = usuarioDAO.findByCorreo(correo);
        if (opt.isEmpty()) return false;
        Usuario u = opt.get();
        return u.getClave().equals(claveSinEncriptar);
    }

    public Optional<Usuario> obtenerUsuarioPorCorreo(String correo) {
        return usuarioDAO.findByCorreo(correo);
    }

    public Optional<Usuario> obtenerUsuarioPorResetToken(String token) {
        return usuarioDAO.findByResetToken(token);
    }

    // Crear token numérico de 6 dígitos
    public String crearTokenParaUsuario(String correo) {
        Optional<Usuario> opt = usuarioDAO.findByCorreo(correo);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("No existe usuario con ese correo");
        }
        Usuario u = opt.get();

        Random random = new Random();
        String token = String.format("%06d", random.nextInt(999999)); // Ej: 123456

        u.setResetToken(token);
        u.setTokenExpira(LocalDateTime.now().plusMinutes(30)); // Expira en 30 minutos
        usuarioDAO.save(u);
        return token;
    }

    // Actualizar contraseña usando token
    public boolean actualizarClavePorToken(String token, String nuevaClave) {
        Optional<Usuario> opt = usuarioDAO.findByResetToken(token);
        if (opt.isEmpty()) return false;
        Usuario u = opt.get();

        if (u.getTokenExpira() == null || LocalDateTime.now().isAfter(u.getTokenExpira())) {
            return false; // Token vencido
        }

        u.setClave(nuevaClave); // Guardar en texto plano
        u.setResetToken(null);  // Limpiar token
        u.setTokenExpira(null);
        usuarioDAO.save(u);
        return true;
    }
}
