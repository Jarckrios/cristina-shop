package com.cristinashop.controller;

import com.cristinashop.model.Pedido;
import com.cristinashop.model.Usuario;
import com.cristinashop.repository.PedidoRepository;
import com.cristinashop.service.PedidoService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
public class CheckoutController {

    private final PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;
    private final ObjectMapper objectMapper;

    public CheckoutController(
            PedidoService pedidoService,
            PedidoRepository pedidoRepository,
            ObjectMapper objectMapper) {

        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/checkout")
    public String mostrarCheckout(
            Model model,
            HttpSession session) {

        Pedido pedido = new Pedido();

        Object tipoEnvioGuardado = session.getAttribute("tipoEnvio");

        if ("EXPRESS".equals(tipoEnvioGuardado)) {
            pedido.setTipoEnvio("EXPRESS");
        } else {
            pedido.setTipoEnvio("NORMAL");
        }

        // Método de pago por defecto al abrir checkout
        pedido.setMetodoPago("TARJETA");

        model.addAttribute("pedido", pedido);

        return "checkout";
    }

    @PostMapping("/checkout")
    public String confirmarCompra(
            @ModelAttribute Pedido pedido,
            @RequestParam("carritoJson") String carritoJson,
            @RequestParam(value = "numeroTarjeta", required = false) String numeroTarjeta,
            @RequestParam(value = "expiracion", required = false) String expiracion,
            @RequestParam(value = "cvv", required = false) String cvv,
            @RequestParam(value = "titular", required = false) String titular,
            @RequestParam(value = "numeroComprobante", required = false) String numeroComprobante,
            @RequestParam(value = "telefonoPayphone", required = false) String telefonoPayphone,
            Authentication authentication,
            HttpSession session,
            Model model) {

        try {

            // 1. Leer los productos del carrito.
            JsonNode productos = objectMapper.readTree(carritoJson);

            if (!productos.isArray() || productos.isEmpty()) {
                throw new IllegalArgumentException(
                        "Tu carrito está vacío.");
            }

            Map<Long, Integer> cantidades = new HashMap<>();

            for (JsonNode item : productos) {

                if (!item.hasNonNull("id")
                        || !item.hasNonNull("cantidad")) {

                    throw new IllegalArgumentException(
                            "Hay productos con información incompleta.");
                }

                long id = item.get("id").asLong();
                int cantidad = item.get("cantidad").asInt();

                if (id <= 0 || cantidad <= 0) {
                    throw new IllegalArgumentException(
                            "Hay cantidades inválidas.");
                }

                if (cantidades.putIfAbsent(id, cantidad) != null) {
                    throw new IllegalArgumentException(
                            "Hay productos duplicados en el carrito.");
                }
            }

            // 2. Validar usuario autenticado.
            if (authentication == null
                    || !(authentication.getPrincipal() instanceof Usuario usuario)) {

                throw new IllegalArgumentException(
                        "Debes iniciar sesión para realizar la compra.");
            }

            // 3. Validar tipo de envío.
            String tipoEnvio = pedido.getTipoEnvio();

            if (tipoEnvio == null || tipoEnvio.isBlank()) {
                tipoEnvio = "NORMAL";
            }

            tipoEnvio = tipoEnvio.trim().toUpperCase();

            if (!tipoEnvio.equals("NORMAL")
                    && !tipoEnvio.equals("EXPRESS")) {

                throw new IllegalArgumentException(
                        "El tipo de envío seleccionado no es válido.");
            }

            pedido.setTipoEnvio(tipoEnvio);

            // 4. Validar y procesar método de pago seleccionado.
            String metodoPago = pedido.getMetodoPago();
            if (metodoPago == null || metodoPago.isBlank()) {
                metodoPago = "TARJETA";
            }
            metodoPago = metodoPago.trim().toUpperCase();
            pedido.setMetodoPago(metodoPago);

            switch (metodoPago) {
                case "TARJETA" -> {
                    String tarjetaLimpia = numeroTarjeta != null ? numeroTarjeta.replaceAll("\\s+", "") : "";
                    if (tarjetaLimpia.length() < 13 || tarjetaLimpia.length() > 19) {
                        throw new IllegalArgumentException("Ingresa un número de tarjeta válido.");
                    }
                    if (expiracion == null || expiracion.isBlank() || cvv == null || cvv.trim().length() < 3) {
                        throw new IllegalArgumentException("Completa la fecha de vencimiento y el CVV de la tarjeta.");
                    }
                    if (titular == null || titular.isBlank()) {
                        throw new IllegalArgumentException("Ingresa el nombre del titular de la tarjeta.");
                    }

                    // Guardar últimos 4 dígitos y referencia de cobro exitoso
                    String ultimos4 = tarjetaLimpia.substring(tarjetaLimpia.length() - 4);
                    pedido.setEstadoPago("PAGADO");
                    pedido.setReferenciaPago("CARD-****" + ultimos4 + "-" + (System.currentTimeMillis() % 100000));
                    pedido.setFechaPago(LocalDateTime.now());
                }

                case "TRANSFERENCIA" -> {
                    if (numeroComprobante == null || numeroComprobante.isBlank()) {
                        throw new IllegalArgumentException("Ingresa el número de comprobante de la transferencia o QR.");
                    }
                    pedido.setEstadoPago("PENDIENTE_VERIFICACION");
                    pedido.setReferenciaPago("COMP-" + numeroComprobante.trim());
                }

                case "PAYPHONE" -> {
                    String celLimpio = telefonoPayphone != null ? telefonoPayphone.replaceAll("\\s+", "") : "";
                    if (celLimpio.length() < 9 || celLimpio.length() > 10) {
                        throw new IllegalArgumentException("Ingresa un número celular válido de PayPhone.");
                    }
                    pedido.setEstadoPago("PAGADO");
                    pedido.setReferenciaPago("PP-+593" + celLimpio + "-" + (System.currentTimeMillis() % 100000));
                    pedido.setFechaPago(LocalDateTime.now());
                }

                default -> throw new IllegalArgumentException("El método de pago seleccionado no es válido.");
            }

            // 5. Normalizar el código del cupón.
            String codigoCupon = pedido.getCodigoCupon();

            if (codigoCupon != null) {
                codigoCupon = codigoCupon.trim().toUpperCase();

                if (codigoCupon.isBlank()) {
                    codigoCupon = null;
                }
            }

            pedido.setCodigoCupon(codigoCupon);

            // 6. Crear pedido y aplicar el cupón desde el servidor.
            Pedido pedidoGuardado = pedidoService.crearPedido(
                    pedido,
                    cantidades,
                    usuario
            );

            session.removeAttribute("tipoEnvio");

            return "redirect:/pedido/confirmacion/"
                    + pedidoGuardado.getId();

        } catch (Exception e) {

            String mensaje = e.getMessage() != null
                    && !e.getMessage().isBlank()
                    ? e.getMessage()
                    : "No se pudo procesar el pedido.";

            model.addAttribute("pedido", pedido);
            model.addAttribute("error", mensaje);

            return "checkout";
        }
    }

    @GetMapping("/pedido/confirmacion/{id}")
    public String mostrarConfirmacion(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Usuario usuario)) {

            return "redirect:/login";
        }

        Pedido pedido = pedidoRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElse(null);

        if (pedido == null) {
            return "redirect:/";
        }

        model.addAttribute("pedido", pedido);

        return "pedido-confirmacion";
    }
}