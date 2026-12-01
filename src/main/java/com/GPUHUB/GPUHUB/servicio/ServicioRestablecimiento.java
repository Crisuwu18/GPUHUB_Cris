package com.GPUHUB.GPUHUB.servicio;

import com.GPUHUB.GPUHUB.modelo.TokenRestablecimiento;
import com.GPUHUB.GPUHUB.modelo.Usuario;
import com.GPUHUB.GPUHUB.repositorio.TokenRestablecimientoRepositorio;
import com.GPUHUB.GPUHUB.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class ServicioRestablecimiento {

    private final UsuarioRepositorio usuarioRepositorio;
    private final TokenRestablecimientoRepositorio tokenRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@gpuhub.local}")
    private String remitente;

    @Value("${app.password-reset.base-url:http://localhost:8080}")
    private String baseUrl;

    private final SecureRandom random = new SecureRandom();

    public ServicioRestablecimiento(UsuarioRepositorio usuarioRepositorio,
                                    TokenRestablecimientoRepositorio tokenRepositorio,
                                    PasswordEncoder passwordEncoder,
                                    JavaMailSender mailSender) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.tokenRepositorio = tokenRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Transactional
    public void solicitar(String correo) {
        usuarioRepositorio.findByCorreo(correo).ifPresent(usuario -> {
            tokenRepositorio.deleteByUsuario_IdUsuario(usuario.getIdUsuario());
            String token = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(randomBytes(32));

            TokenRestablecimiento registro = new TokenRestablecimiento();
            registro.setUsuario(usuario);
            registro.setTokenHash(hash(token));
            registro.setExpiracion(Instant.now().plusSeconds(1800));
            tokenRepositorio.save(registro);

            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(usuario.getCorreo());
            mensaje.setSubject("Restablece tu contraseña de GPUHUB");
            mensaje.setText("Usa este enlace dentro de 30 minutos:\n"
                    + baseUrl + "/recuperar?token=" + token);
            mailSender.send(mensaje);
        });
    }

    @Transactional
    public void restablecer(String token, String nuevaContrasena) {
        TokenRestablecimiento registro = tokenRepositorio.findByTokenHash(hash(token))
                .orElseThrow(() -> new IllegalArgumentException("El enlace no es válido."));
        if (registro.isUsado()) {
            throw new IllegalArgumentException("El enlace ya fue utilizado.");
        }
        if (registro.getExpiracion().isBefore(Instant.now())) {
            throw new IllegalArgumentException("El enlace ha expirado.");
        }
        validarContrasena(nuevaContrasena);

        Usuario usuario = registro.getUsuario();
        usuario.setPassword(passwordEncoder.encode(nuevaContrasena));
        usuarioRepositorio.save(usuario);
        registro.setUsado(true);
        tokenRepositorio.save(registro);
    }

    public boolean contrasenaValida(String contrasena) {
        if (contrasena == null || contrasena.length() < 12 || contrasena.length() > 72) {
            return false;
        }
        return contrasena.matches(".*[a-z].*")
                && contrasena.matches(".*[A-Z].*")
                && contrasena.matches(".*\\d.*")
                && contrasena.matches(".*[^A-Za-z0-9].*");
    }

    private void validarContrasena(String contrasena) {
        if (!contrasenaValida(contrasena)) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener 12 caracteres e incluir mayúscula, minúscula, número y símbolo.");
        }
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }

    private String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] value = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(value.length * 2);
            for (byte item : value) {
                hex.append(String.format("%02x", item));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo proteger el enlace.", e);
        }
    }
}
