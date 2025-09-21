package proyecto.cuidadomental.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import proyecto.cuidadomental.model.entity.Usuario;
import proyecto.cuidadomental.model.service.EmailService;
import proyecto.cuidadomental.model.service.UsuarioService;

@Controller
public class InicioController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UsuarioService usuarioService;

    @Value("${app.url}")
    private String appUrl;

    @GetMapping("/")
    public String mostrarInicio(Model model) {
        return "plantillas/index";
    }

    @GetMapping("/iniciar_sesion")
    public String mostrarLoginForm() {
        return "plantillas/iniciar_sesion";
    }

    @PostMapping("/iniciar_sesion")
    public String procesarLogin(@RequestParam String correo,
                               @RequestParam String clave,
                               Model model,
                               HttpSession session) {

        if (usuarioService.autenticarUsuario(correo, clave)) {
            session.setAttribute("usuarioLogueado", correo);
            return "redirect:/tablero";
        } else {
            model.addAttribute("error", "Correo o contraseña incorrectos");
            return "plantillas/index";
        }
    }

    @GetMapping("/tablero")
    public String mostrarDashboard(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/iniciar_sesion";
        }
        model.addAttribute("correo", session.getAttribute("usuarioLogueado"));
        return "plantillas/tablero";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/registro")
    public String mostrarFormularioRegistro() {
        return "plantillas/registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String nombreCompleto,
                              @RequestParam String telefono,
                              @RequestParam String correo,
                              @RequestParam String clave,
                              Model model) {


        if (usuarioService.obtenerUsuarioPorCorreo(correo).isPresent()) {
            model.addAttribute("error", "El correo ya está registrado");
            return "plantillas/registro";
        }

        String regex = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&.])[A-Za-z\\d@$!%*?&.]{6,}$";
        if (!clave.matches(regex)) {
            model.addAttribute("error", "⚠️ La contraseña debe tener al menos 6 caracteres, una mayúscula, un número y un carácter especial (@$!%*?&.)");
            return "plantillas/registro";
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombreCompleto(nombreCompleto);
        nuevoUsuario.setTelefono(telefono);
        nuevoUsuario.setCorreo(correo);
        nuevoUsuario.setClave(clave);

        usuarioService.guardarUsuario(nuevoUsuario);

        model.addAttribute("exito", "✅ Usuario registrado correctamente. Ahora puedes iniciar sesión.");
        return "plantillas/iniciar_sesion";
    }

    @GetMapping("/recuperar_contrasena")
    public String mostrarRecuperacion() {
        return "plantillas/recuperar_contrasena";
    }

    @PostMapping("/recuperar_contrasena")
    public String procesarRecuperacion(@RequestParam String correo, Model model) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorCorreo(correo);

        if (usuarioOpt.isPresent()) {
            try {
                String token = usuarioService.crearTokenParaUsuario(correo);
                String link = appUrl + "/restablecer_contrasena?token=" + token;

                String asunto = "Recuperación de contraseña - Asociación Colombiana de Salud Mental";
                String cuerpo = "Hola " + usuarioOpt.get().getNombreCompleto() + ",\n\n"
                              + "Haz clic en el siguiente enlace (válido 30 minutos):\n\n"
                              + link + "\n\n"
                              + "Si no solicitaste esto, ignora este correo.\n\n";

                emailService.enviarCorreoTextoPlano(correo, asunto, cuerpo);
                model.addAttribute("exito", "Se ha enviado un enlace a tu correo para restablecer la contraseña.");
            } catch (Exception e) {
                model.addAttribute("error", "No fue posible enviar el correo. Intenta más tarde.");
            }
        } else {
            model.addAttribute("error", "El correo electrónico no está registrado.");
        }
        return "plantillas/recuperar_contrasena";
    }

    @GetMapping("/restablecer_contrasena")
    public String mostrarFormularioRestablecer(@RequestParam(required = false) String token, Model model) {
        if (token == null || token.isBlank()) {
            model.addAttribute("error", "Token inválido.");
            return "plantillas/recuperar_contrasena";
        }
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorResetToken(token);
        if (usuarioOpt.isEmpty() || usuarioOpt.get().getTokenExpira() == null
                || java.time.LocalDateTime.now().isAfter(usuarioOpt.get().getTokenExpira())) {
            model.addAttribute("error", "Token inválido o expirado.");
            return "plantillas/recuperar_contrasena";
        }
        model.addAttribute("token", token);
        return "plantillas/restablecer_contrasena";
    }

    @PostMapping("/restablecer_contrasena")
    public String procesarRestablecer(@RequestParam String token,
                                     @RequestParam String nuevaClave,
                                     @RequestParam String confirmarClave,
                                     Model model) {
        if (!nuevaClave.equals(confirmarClave)) {
            model.addAttribute("error", "Las contraseñas no coinciden.");
            model.addAttribute("token", token);
            return "plantillas/restablecer_contrasena";
        }

        boolean ok = usuarioService.actualizarClavePorToken(token, nuevaClave);
        if (ok) {
            model.addAttribute("exito", "Contraseña actualizada correctamente.");
            return "plantillas/iniciar_sesion";
        } else {
            model.addAttribute("error", "Token inválido o expirado.");
            return "plantillas/recuperar_contrasena";
        }
    }
}
