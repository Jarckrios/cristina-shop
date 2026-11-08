
package com.cristinashop.controller;

import com.cristinashop.model.Cupon;
import com.cristinashop.service.CuponService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/cupones")
public class CuponController {

    private final CuponService cuponService;

    public CuponController(CuponService cuponService) {
        this.cuponService = cuponService;
    }

    @GetMapping("/validar")
    public ResponseEntity<Map<String, Object>> validarCupon(
            @RequestParam String codigo) {

        Map<String, Object> respuesta = new HashMap<>();

        try {
            Cupon cupon = cuponService.validarCupon(codigo);

            respuesta.put("valido", true);
            respuesta.put("codigo", cupon.getCodigo());
            respuesta.put("porcentaje", cupon.getPorcentajeDescuento());
            respuesta.put("descripcion", cupon.getDescripcion());
            respuesta.put("mensaje", "¡Cupón aplicado correctamente!");

            return ResponseEntity.ok(respuesta);

        } catch (IllegalArgumentException e) {

            respuesta.put("valido", false);
            respuesta.put("mensaje", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }
}
