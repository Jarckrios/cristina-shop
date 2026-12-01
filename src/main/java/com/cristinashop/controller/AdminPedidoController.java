package com.cristinashop.controller;

import com.cristinashop.model.Pedido;
import com.cristinashop.repository.PedidoRepository;
import com.cristinashop.service.NotificacionService;
import com.cristinashop.service.PedidoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    private final PedidoRepository pedidoRepository;
    private final NotificacionService notificacionService;
    private final PedidoService pedidoService;

    private static final List<String> ESTADOS = List.of(
        "PENDIENTE",
        "CONFIRMADO",
        "ENVIADO",
        "ENTREGADO",
        "CANCELADO"
    );

    public AdminPedidoController(
            PedidoRepository pedidoRepository,
            NotificacionService notificacionService,
            PedidoService pedidoService) {

        this.pedidoRepository = pedidoRepository;
        this.notificacionService = notificacionService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String listarPedidos(Model model) {

        model.addAttribute(
            "pedidos",
            pedidoRepository.findAllByOrderByFechaPedidoDesc()
        );

        model.addAttribute("estados", ESTADOS);

        return "admin/pedidos";
    }

    // APROBAR PAGO POR TRANSFERENCIA / QR
    @PostMapping("/{id}/aprobar-pago")
    public String aprobarPago(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Optional<Pedido> resultado = pedidoRepository.findById(id);

        if (resultado.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                "error",
                "No se encontró el pedido."
            );
            return "redirect:/admin/pedidos";
        }

        Pedido pedido = resultado.get();

        if ("PAGADO".equals(pedido.getEstadoPago())) {
            redirectAttributes.addFlashAttribute(
                "exito",
                "El pago de este pedido ya estaba aprobado."
            );
            return "redirect:/admin/pedidos";
        }

        pedidoService.aprobarPagoTransferencia(id);

        notificacionService.crear(
            pedido,
            "Pago verificado - Pedido #" + id,
            "Tu transferencia ha sido verificada y tu pedido está confirmado.",
            "PAGO"
        );

        redirectAttributes.addFlashAttribute(
            "exito",
            "El pago del pedido #" + id + " fue aprobado y el pedido pasó a CONFIRMADO."
        );

        return "redirect:/admin/pedidos";
    }

    // ACTUALIZAR ESTADO DEL PEDIDO
    @PostMapping("/{id}/estado")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {

        String nuevoEstado = estado.trim().toUpperCase();

        if (!ESTADOS.contains(nuevoEstado)) {
            redirectAttributes.addFlashAttribute(
                "error",
                "El estado seleccionado no es válido."
            );

            return "redirect:/admin/pedidos";
        }

        Optional<Pedido> resultado = pedidoRepository.findById(id);

        if (resultado.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                "error",
                "No se encontró el pedido."
            );

            return "redirect:/admin/pedidos";
        }

        Pedido pedido = resultado.get();

        String estadoAnterior = pedido.getEstado();

        if (estadoAnterior.equals(nuevoEstado)) {
            redirectAttributes.addFlashAttribute(
                "exito",
                "El pedido ya tenía ese estado."
            );

            return "redirect:/admin/pedidos";
        }

        pedido.setEstado(nuevoEstado);

        if ("ENVIADO".equals(nuevoEstado)
                && pedido.getFechaEnvio() == null) {

            pedido.setFechaEnvio(LocalDateTime.now());
        }

        pedidoRepository.save(pedido);

        String titulo = "Actualización de tu pedido #" + id;
        String mensaje;

        switch (nuevoEstado) {
            case "CONFIRMADO":
                mensaje = "Tu pedido ha sido confirmado y comenzará su preparación.";
                break;

            case "ENVIADO":
                mensaje = "¡Buenas noticias! Tu pedido ha sido enviado.";
                break;

            case "ENTREGADO":
                mensaje = "Tu pedido ha sido marcado como entregado. ¡Gracias por comprar en Cristina Shop!";
                break;

            case "CANCELADO":
                mensaje = "Tu pedido ha sido cancelado. Puedes consultar los detalles en Mis pedidos.";
                break;

            default:
                mensaje = "El estado de tu pedido ahora es: " + nuevoEstado + ".";
                break;
        }

        notificacionService.crear(
            pedido,
            titulo,
            mensaje,
            "PEDIDO_ESTADO"
        );

        redirectAttributes.addFlashAttribute(
            "exito",
            "El estado del pedido #" + id + " se actualizó correctamente."
        );

        return "redirect:/admin/pedidos";
    }

    // ACTUALIZAR INFORMACIÓN DE ENVÍO
    @PostMapping("/{id}/envio")
    public String actualizarEnvio(
            @PathVariable Long id,
            @RequestParam(required = false) String empresaTransporte,
            @RequestParam(required = false) String numeroGuia,
            @RequestParam(required = false) String fechaEnvio,
            @RequestParam(required = false) String observaciones,
            RedirectAttributes redirectAttributes) {

        Optional<Pedido> resultado = pedidoRepository.findById(id);

        if (resultado.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                "error",
                "No se encontró el pedido."
            );

            return "redirect:/admin/pedidos";
        }

        Pedido pedido = resultado.get();

        String empresaAnterior = pedido.getEmpresaTransporte();
        String guiaAnterior = pedido.getNumeroGuia();
        LocalDateTime fechaAnterior = pedido.getFechaEnvio();
        String observacionesAnteriores = pedido.getObservaciones();

        String nuevaEmpresa = limpiarTexto(empresaTransporte);
        String nuevaGuia = limpiarTexto(numeroGuia);
        String nuevasObservaciones = limpiarTexto(observaciones);

        LocalDateTime nuevaFecha;

        try {
            if (fechaEnvio != null && !fechaEnvio.isBlank()) {
                nuevaFecha = LocalDateTime.parse(fechaEnvio);
            } else {
                nuevaFecha = null;
            }
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute(
                "error",
                "La fecha de envío no tiene un formato válido."
            );

            return "redirect:/admin/pedidos";
        }

        boolean huboCambios =
                !Objects.equals(empresaAnterior, nuevaEmpresa)
                || !Objects.equals(guiaAnterior, nuevaGuia)
                || !Objects.equals(fechaAnterior, nuevaFecha)
                || !Objects.equals(observacionesAnteriores, nuevasObservaciones);

        pedido.setEmpresaTransporte(nuevaEmpresa);
        pedido.setNumeroGuia(nuevaGuia);
        pedido.setFechaEnvio(nuevaFecha);
        pedido.setObservaciones(nuevasObservaciones);

        pedidoRepository.save(pedido);

        if (huboCambios) {

            String mensaje = "Se ha actualizado la información de envío de tu pedido.";

            if (nuevaEmpresa != null) {
                mensaje += " Empresa de transporte: " + nuevaEmpresa + ".";
            }

            if (nuevaGuia != null) {
                mensaje += " Número de guía: " + nuevaGuia + ".";
            }

            notificacionService.crear(
                pedido,
                "Información de envío actualizada",
                mensaje,
                "ENVIO"
            );
        }

        redirectAttributes.addFlashAttribute(
            "exito",
            huboCambios
                ? "La información de envío se guardó y se notificó al cliente."
                : "No había cambios en la información de envío."
        );

        return "redirect:/admin/pedidos";
    }

    private String limpiarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }
}