package com.cristinashop.controller;

import com.cristinashop.model.Usuario;
import com.cristinashop.repository.PedidoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MisPedidosController {

    private final PedidoRepository pedidoRepository;

    public MisPedidosController(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/mis-pedidos")
    public String mostrarMisPedidos(Authentication authentication, Model model) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        model.addAttribute(
            "pedidos",
            pedidoRepository.findByUsuario_IdOrderByFechaPedidoDesc(usuario.getId())
        );

        return "mis-pedidos";
    }
}