package com.GPUHUB.GPUHUB.controlador.usuario;

import com.GPUHUB.GPUHUB.modelo.Trabajador;
import com.GPUHUB.GPUHUB.modelo.Usuario;
import com.GPUHUB.GPUHUB.servicio.TrabajadorServicio;
import com.GPUHUB.GPUHUB.servicio.UsuarioServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/trabajadores")
public class TrabajadorControlador {

    private final UsuarioServicio usuarioServicio;
    private final TrabajadorServicio trabajadorServicio;
    private final PasswordEncoder passwordEncoder;

    public TrabajadorControlador(UsuarioServicio usuarioServicio,
                                 TrabajadorServicio trabajadorServicio,
                                 PasswordEncoder passwordEncoder) {
        this.usuarioServicio = usuarioServicio;
        this.trabajadorServicio = trabajadorServicio;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardarTrabajador(
            @ModelAttribute("trabajador") Trabajador trabajador,
            @RequestParam("fechaAcceso") String fechaAcceso,
            @AuthenticationPrincipal UserDetails usuarioActual,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
            trabajador.setTienda(usuario.getTienda());
            trabajador.setRol("TRABAJADOR");
            trabajador.setFechaAcceso(LocalDate.parse(fechaAcceso));
            trabajador.setEstado(1);

            boolean nuevo = trabajador.getIdTrabajador() == null;
            String dni = trabajador.getDni() == null
                    ? ""
                    : trabajador.getDni().trim();

            if (!dni.matches("\\d{8}")) {
                return mostrarErrorFormulario(model, trabajador, nuevo,
                        "El DNI debe tener exactamente 8 dígitos.");
            }

            trabajador.setDni(dni);
            Optional<Trabajador> trabajadorPorDni = trabajadorServicio.buscarPorDni(dni);
            if (trabajadorPorDni.isPresent()
                    && (nuevo || !trabajadorPorDni.get().getIdTrabajador().equals(trabajador.getIdTrabajador()))) {
                return mostrarErrorFormulario(model, trabajador, nuevo,
                        "Ya existe un trabajador con este DNI.");
            }

            String telefono = trabajador.getTelefono() == null
                    ? ""
                    : trabajador.getTelefono().trim();
            if (!telefono.matches("\\d{9}")) {
                return mostrarErrorFormulario(model, trabajador, nuevo,
                        "El teléfono debe tener exactamente 9 dígitos.");
            }

            trabajador.setTelefono(telefono);
            Optional<Trabajador> trabajadorPorTelefono = trabajadorServicio.buscarPorTelefono(telefono);
            if (trabajadorPorTelefono.isPresent()
                    && (nuevo || !trabajadorPorTelefono.get().getIdTrabajador().equals(trabajador.getIdTrabajador()))) {
                return mostrarErrorFormulario(model, trabajador, nuevo,
                        "Ya existe un trabajador con este teléfono.");
            }

            if (trabajador.getPassword() != null && !trabajador.getPassword().isBlank()) {
                trabajador.setPassword(passwordEncoder.encode(trabajador.getPassword()));
            }

            trabajadorServicio.guardar(trabajador);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    nuevo ? "Trabajador registrado correctamente." : "Trabajador actualizado correctamente.");
            return "redirect:/trabajadores/nuevo";
        } catch (Exception e) {
            model.addAttribute("error", "No se pudo guardar el trabajador.");
            model.addAttribute("trabajador", trabajador);
            model.addAttribute("usuario", usuarioServicio.buscarPorCorreo(usuarioActual.getUsername()));
            model.addAttribute("fechaActual", LocalDate.now().toString());
            return "nuevo-trabajador";
        }
    }

    private String mostrarErrorFormulario(Model model,
                                          Trabajador trabajador,
                                          boolean nuevo,
                                          String mensaje) {
        model.addAttribute("error", mensaje);
        model.addAttribute("trabajador", trabajador);
        model.addAttribute("fechaActual", LocalDate.now().toString());
        return nuevo ? "nuevo-trabajador" : "editar-trabajador";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(
            @AuthenticationPrincipal UserDetails usuarioActual,
            Model model) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        if (model.containsAttribute("trabajador")) {
            Trabajador trabajador = (Trabajador) model.asMap().get("trabajador");
            trabajador.setTienda(usuario.getTienda());
            trabajador.setRol("TRABAJADOR");
            trabajador.setEstado(1);
        } else {
            Trabajador trabajador = new Trabajador();
            trabajador.setTienda(usuario.getTienda());
            trabajador.setRol("TRABAJADOR");
            trabajador.setEstado(1);
            model.addAttribute("trabajador", trabajador);
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("fechaActual", LocalDate.now().toString());
        return "nuevo-trabajador";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEdicion(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails usuarioActual,
            Model model) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        Trabajador trabajador = trabajadorServicio.buscarPorId(id);
        if (!perteneceATienda(trabajador, usuario)) {
            throw new IllegalArgumentException("El trabajador no pertenece a esta tienda.");
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("trabajador", trabajador);
        model.addAttribute("fechaActual", LocalDate.now().toString());
        return "editar-trabajador";
    }

    @GetMapping("/obtener/{id}")
    @ResponseBody
    public ResponseEntity<?> obtenerTrabajador(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails usuarioActual) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        Trabajador trabajador = trabajadorServicio.buscarPorId(id);
        if (!perteneceATienda(trabajador, usuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No tiene permisos para ver este trabajador."));
        }

        return ResponseEntity.ok(Map.of(
                "id", trabajador.getIdTrabajador(),
                "dni", trabajador.getDni(),
                "nombres", trabajador.getNombres(),
                "apellidos", trabajador.getApellidos(),
                "telefono", trabajador.getTelefono(),
                "fechaAcceso", trabajador.getFechaAcceso(),
                "rol", trabajador.getRol()));
    }

    @PostMapping("/actualizar/{id}")
    @ResponseBody
    public ResponseEntity<?> actualizarTrabajador(
            @PathVariable Long id,
            @RequestParam Map<String, String> parametros,
            @AuthenticationPrincipal UserDetails usuarioActual) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        Trabajador trabajador = trabajadorServicio.buscarPorId(id);
        if (!perteneceATienda(trabajador, usuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No tiene permisos para editar este trabajador."));
        }

        if (parametros.get("telefono") != null) {
            trabajador.setTelefono(parametros.get("telefono"));
        }
        if (parametros.get("rol") != null) {
            trabajador.setRol(parametros.get("rol"));
        }
        if (parametros.get("password") != null && !parametros.get("password").isBlank()) {
            trabajador.setPassword(passwordEncoder.encode(parametros.get("password")));
        }

        trabajadorServicio.actualizar(trabajador);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Trabajador actualizado correctamente."));
    }

    @DeleteMapping("/eliminar/{id}")
    @ResponseBody
    public ResponseEntity<?> eliminarTrabajador(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails usuarioActual) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        Trabajador trabajador = trabajadorServicio.buscarPorId(id);
        if (!perteneceATienda(trabajador, usuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No tiene permisos para eliminar este trabajador."));
        }

        trabajadorServicio.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Trabajador eliminado correctamente."));
    }

    @PostMapping("/actualizar-fecha/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> actualizarFechaAcceso(
            @PathVariable Long id,
            @RequestParam("fechaAcceso") String fechaAcceso,
            @AuthenticationPrincipal UserDetails usuarioActual) {

        Usuario usuario = usuarioServicio.buscarPorCorreo(usuarioActual.getUsername());
        Trabajador trabajador = trabajadorServicio.buscarPorId(id);
        if (!perteneceATienda(trabajador, usuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No tiene permisos para modificar este trabajador."));
        }

        try {
            trabajador.setFechaAcceso(LocalDate.parse(fechaAcceso));
            trabajadorServicio.actualizar(trabajador);
            return ResponseEntity.ok(Map.of("mensaje", "Fecha actualizada correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "La fecha indicada no es válida."));
        }
    }

    private boolean perteneceATienda(Trabajador trabajador, Usuario usuario) {
        return trabajador != null
                && trabajador.getTienda() != null
                && usuario != null
                && usuario.getTienda() != null
                && trabajador.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda());
    }
}
