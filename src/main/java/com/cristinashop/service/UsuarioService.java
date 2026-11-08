
package com.cristinashop.service;

import com.cristinashop.model.Usuario;
import com.cristinashop.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // INICIAR SESION
    // ==========================================

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        return usuarioRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new UsernameNotFoundException(
                        "No existe una cuenta con ese correo"
                )
        );
    }

    // ==========================================
    // REGISTRAR USUARIO
    // ==========================================

    public Usuario registrar(
            String nombres,
            String apellidos,
            String cedula,
            String email,
            String telefono,
            String password) {

        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("Ingresa tus nombres");
        }

        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Ingresa tus apellidos");
        }

        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu cédula");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu correo");
        }

        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu teléfono");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Ingresa una contraseña");
        }

        nombres = nombres.trim().replaceAll("\\s+", " ");
        apellidos = apellidos.trim().replaceAll("\\s+", " ");
        cedula = cedula.trim();
        email = email.trim().toLowerCase();
        telefono = telefono.trim();

        // Validar nombres y apellidos
        String patronNombre = "[\\p{L}]+(?:\\s+[\\p{L}]+)*";

        if (!nombres.matches(patronNombre)) {
            throw new IllegalArgumentException(
                    "Los nombres solo pueden contener letras y espacios"
            );
        }

        if (!apellidos.matches(patronNombre)) {
            throw new IllegalArgumentException(
                    "Los apellidos solo pueden contener letras y espacios"
            );
        }

        if (nombres.length() > 80 || apellidos.length() > 80) {
            throw new IllegalArgumentException(
                    "Los nombres o apellidos superan los 80 caracteres"
            );
        }

        // Validar cédula ecuatoriana
        if (!validarCedulaEcuatoriana(cedula)) {
            throw new IllegalArgumentException(
                    "La cédula ecuatoriana no es válida"
            );
        }

        if (usuarioRepository.existsByCedula(cedula)) {
            throw new IllegalArgumentException(
                    "Esta cédula ya está registrada"
            );
        }

        // Validar correo electrónico
        String patronEmail =
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(patronEmail) || email.length() > 120) {
            throw new IllegalArgumentException(
                    "Ingresa un correo electrónico válido"
            );
        }

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Este correo ya está registrado"
            );
        }

        // Validar teléfono ecuatoriano
        if (!telefono.matches("09\\d{8}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener 10 dígitos y comenzar con 09"
            );
        }

        // Validar contraseña
        validarPassword(password);

        // Crear usuario
        Usuario usuario = new Usuario();

        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCedula(cedula);
        usuario.setEmail(email);
        usuario.setTelefono(telefono);

        // Cifrar contraseña
        usuario.setPassword(passwordEncoder.encode(password));

        // Rol predeterminado
        usuario.setRol("CLIENTE");

        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // ACTUALIZAR PERFIL
    // ==========================================

    public Usuario actualizarPerfil(
            Long id,
            String nombres,
            String apellidos,
            String telefono) {

        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa tus nombres"
            );
        }

        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa tus apellidos"
            );
        }

        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa tu teléfono"
            );
        }

        nombres = nombres.trim().replaceAll("\\s+", " ");
        apellidos = apellidos.trim().replaceAll("\\s+", " ");
        telefono = telefono.trim();

        String patronNombre = "[\\p{L}]+(?:\\s+[\\p{L}]+)*";

        if (!nombres.matches(patronNombre) || nombres.length() > 80) {
            throw new IllegalArgumentException(
                    "Los nombres solo pueden contener letras y espacios"
            );
        }

        if (!apellidos.matches(patronNombre) || apellidos.length() > 80) {
            throw new IllegalArgumentException(
                    "Los apellidos solo pueden contener letras y espacios"
            );
        }

        if (!telefono.matches("09\\d{8}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener 10 dígitos y comenzar con 09"
            );
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"
                        )
                );

        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setTelefono(telefono);

        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // CAMBIAR CONTRASEÑA
    // ==========================================

    public void cambiarPassword(
            Long id,
            String passwordActual,
            String passwordNueva,
            String confirmarPassword) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"
                        )
                );

        if (passwordActual == null || passwordActual.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa tu contraseña actual"
            );
        }

        if (!passwordEncoder.matches(
                passwordActual,
                usuario.getPassword())) {

            throw new IllegalArgumentException(
                    "La contraseña actual es incorrecta"
            );
        }

        if (passwordNueva == null || passwordNueva.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingresa una nueva contraseña"
            );
        }

        if (!passwordNueva.equals(confirmarPassword)) {
            throw new IllegalArgumentException(
                    "Las contraseñas nuevas no coinciden"
            );
        }

        validarPassword(passwordNueva);

        usuario.setPassword(
                passwordEncoder.encode(passwordNueva)
        );

        usuarioRepository.save(usuario);
    }

    // ==========================================
    // VALIDAR CONTRASEÑA
    // ==========================================

    private void validarPassword(String password) {

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException(
                    "La contraseña necesita una mayúscula"
            );
        }

        if (!password.matches(".*[a-z].*")) {
            throw new IllegalArgumentException(
                    "La contraseña necesita una minúscula"
            );
        }

        if (!password.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                    "La contraseña necesita un número"
            );
        }

        if (!password.matches(".*[^\\p{L}\\p{N}\\s].*")) {
            throw new IllegalArgumentException(
                    "La contraseña necesita un carácter especial"
            );
        }
    }

    // ==========================================
    // VALIDAR CÉDULA ECUATORIANA
    // ==========================================

    private boolean validarCedulaEcuatoriana(String cedula) {

        if (cedula == null || !cedula.matches("\\d{10}")) {
            return false;
        }

        int provincia = Integer.parseInt(
                cedula.substring(0, 2)
        );

        int tercerDigito = Character.getNumericValue(
                cedula.charAt(2)
        );

        if (provincia < 1 || provincia > 24 || tercerDigito >= 6) {
            return false;
        }

        int[] coeficientes = {
                2, 1, 2, 1, 2, 1, 2, 1, 2
        };

        int suma = 0;

        for (int i = 0; i < 9; i++) {

            int valor = Character.getNumericValue(
                    cedula.charAt(i)
            ) * coeficientes[i];

            if (valor >= 10) {
                valor -= 9;
            }

            suma += valor;
        }

        int verificador;

        if (suma % 10 == 0) {
            verificador = 0;
        } else {
            verificador = 10 - (suma % 10);
        }

        return verificador ==
                Character.getNumericValue(cedula.charAt(9));
    }
}
