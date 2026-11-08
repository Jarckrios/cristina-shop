
package com.cristinashop.service;

import com.cristinashop.model.Cupon;
import com.cristinashop.repository.CuponRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class CuponService {

    private final CuponRepository cuponRepository;

    public CuponService(CuponRepository cuponRepository) {
        this.cuponRepository = cuponRepository;
    }

    @Transactional(readOnly = true)
    public Cupon validarCupon(String codigo) {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa un código de cupón.");
        }

        String codigoNormalizado = codigo.trim().toUpperCase(Locale.ROOT);

        Cupon cupon = cuponRepository.findByCodigoIgnoreCase(codigoNormalizado)
                .orElseThrow(() ->
                        new IllegalArgumentException("El cupón no existe.")
                );

        LocalDate hoy = LocalDate.now();

        if (!cupon.isActivo()) {
            throw new IllegalArgumentException("Este cupón está desactivado.");
        }

        if (hoy.isBefore(cupon.getFechaInicio())) {
            throw new IllegalArgumentException("Este cupón todavía no está disponible.");
        }

        if (hoy.isAfter(cupon.getFechaVencimiento())) {
            throw new IllegalArgumentException("Este cupón ha vencido.");
        }

        if (cupon.getUsosActuales() >= cupon.getUsosMaximos()) {
            throw new IllegalArgumentException("Este cupón alcanzó su límite de usos.");
        }

        BigDecimal porcentaje = cupon.getPorcentajeDescuento();

        if (porcentaje == null ||
                porcentaje.compareTo(BigDecimal.ZERO) <= 0 ||
                porcentaje.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("El porcentaje del cupón no es válido.");
        }

        return cupon;
    }

    public BigDecimal calcularDescuento(BigDecimal subtotal, Cupon cupon) {

        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        return subtotal
                .multiply(cupon.getPorcentajeDescuento())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    @Transactional
    public void registrarUso(String codigo) {

        Cupon cupon = validarCupon(codigo);

        cupon.setUsosActuales(cupon.getUsosActuales() + 1);

        cuponRepository.save(cupon);
    }
}
