package com.cristinashop.controller;

import com.cristinashop.model.Pedido;
import com.cristinashop.model.Usuario;
import com.cristinashop.repository.PedidoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.Authentication;

import java.util.Optional;

@Controller
@RequestMapping("/mis-pedidos")
public class DetallePedidoController {

    private final PedidoRepository pedidoRepository;

    public DetallePedidoController(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/{id}")
    public String mostrarDetalle(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        Optional<Pedido> resultado =
                pedidoRepository.findByIdAndUsuario_Id(id, usuario.getId());

        if (resultado.isEmpty()) {
            return "redirect:/mis-pedidos";
        }

        model.addAttribute("pedido", resultado.get());

        return "pedido-detalle";
    }
}