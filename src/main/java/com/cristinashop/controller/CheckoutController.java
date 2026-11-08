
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

        model.addAttribute("pedido", pedido);

        return "checkout";
    }

    @PostMapping("/checkout")
    public String confirmarCompra(
            @ModelAttribute Pedido pedido,
            @RequestParam("carritoJson") String carritoJson,
            Authentication authentication,
            HttpSession session,
            Model model) {

        try {

            // Leer los productos del carrito.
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

            // Validar usuario autenticado.
            if (authentication == null
                    || !(authentication.getPrincipal() instanceof Usuario usuario)) {

                throw new IllegalArgumentException(
                        "Debes iniciar sesión para realizar la compra.");
            }

            // Validar tipo de envío.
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

            // Normalizar el código del cupón.
            String codigoCupon = pedido.getCodigoCupon();

            if (codigoCupon != null) {
                codigoCupon = codigoCupon.trim().toUpperCase();

                if (codigoCupon.isBlank()) {
                    codigoCupon = null;
                }
            }

            pedido.setCodigoCupon(codigoCupon);

            // Crear pedido y aplicar el cupón desde el servidor.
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
