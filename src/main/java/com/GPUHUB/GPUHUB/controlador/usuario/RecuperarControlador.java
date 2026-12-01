package com.GPUHUB.GPUHUB.controlador.usuario;

import com.GPUHUB.GPUHUB.servicio.ServicioRestablecimiento;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecuperarControlador {

    private final ServicioRestablecimiento restablecimiento;

    public RecuperarControlador(ServicioRestablecimiento restablecimiento) {
        this.restablecimiento = restablecimiento;
    }

    @GetMapping("/recuperar")
    public String mostrarFormularioRecuperar(
            @RequestParam(value = "token", required = false) String token,
            Model model) {
        model.addAttribute("token", token);
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String procesarRecuperacion(
            @RequestParam(value = "correo", required = false) String correo,
            @RequestParam(value = "token", required = false) String token,
            @RequestParam(value = "nuevaContrasena", required = false) String nuevaContrasena,
            @RequestParam(value = "confirmarContrasena", required = false) String confirmarContrasena,
            Model model
    ) {
        try {
            if (token != null && !token.isBlank()) {
                if (!nuevaContrasena.equals(confirmarContrasena)) {
                    model.addAttribute("error", "Las contraseñas no coinciden.");
                    model.addAttribute("token", token);
                    return "recuperar";
                }
                restablecimiento.restablecer(token, nuevaContrasena);
                model.addAttribute("mensajeExito", "Contraseña restablecida correctamente.");
                model.addAttribute("token", null);
                return "recuperar";
            }
            if (correo == null || correo.isBlank()) {
                model.addAttribute("error", "Ingresa tu correo.");
                return "recuperar";
            }
            restablecimiento.solicitar(correo.trim());
            model.addAttribute("mensajeExito",
                    "Si la cuenta existe, recibirás un enlace de recuperación.");
            return "recuperar";
        } catch (Exception e) {
            model.addAttribute("error", "No se pudo completar la solicitud.");
            return "recuperar";
        }
    }
} 