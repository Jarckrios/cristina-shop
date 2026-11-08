
package com.cristinashop.service;

import com.cristinashop.model.DetallePedido;
import com.cristinashop.model.Pedido;
import com.cristinashop.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstadisticaService {

    private final PedidoRepository pedidoRepository;

    public EstadisticaService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticas() {

        List<Pedido> pedidos =
                pedidoRepository.findAllByOrderByFechaPedidoDesc();

        BigDecimal ventasTotales = BigDecimal.ZERO;

        long pedidosPendientes = 0;
        long pedidosEntregados = 0;
        long totalProductosVendidos = 0;

        Map<String, Integer> productosVendidos = new LinkedHashMap<>();

        for (Pedido pedido : pedidos) {

            String estado = pedido.getEstado() == null
                    ? ""
                    : pedido.getEstado().trim().toUpperCase();

            if (estado.equals("PENDIENTE")) {
                pedidosPendientes++;
            }

            if (estado.equals("ENTREGADO")) {
                pedidosEntregados++;
            }

            // Los pedidos cancelados no cuentan como ventas.
            if (estado.equals("CANCELADO")) {
                continue;
            }

            if (pedido.getTotal() != null) {
                ventasTotales = ventasTotales.add(pedido.getTotal());
            }

            if (pedido.getDetalles() != null) {

                for (DetallePedido detalle : pedido.getDetalles()) {

                    if (detalle.getCantidad() == null) {
                        continue;
                    }

                    String nombre = detalle.getNombreProducto();

                    if (nombre == null || nombre.isBlank()) {
                        nombre = "Producto sin nombre";
                    }

                    productosVendidos.merge(
                            nombre,
                            detalle.getCantidad(),
                            Integer::sum
                    );

                    totalProductosVendidos += detalle.getCantidad();
                }
            }
        }

        List<Map<String, Object>> productosMasVendidos =
                productosVendidos.entrySet()
                        .stream()
                        .sorted(Map.Entry.<String, Integer>comparingByValue()
                                .reversed())
                        .limit(5)
                        .map(entrada -> {
                            Map<String, Object> producto = new LinkedHashMap<>();
                            producto.put("nombre", entrada.getKey());
                            producto.put("cantidad", entrada.getValue());
                            return producto;
                        })
                        .toList();

        List<Pedido> pedidosRecientes = pedidos.stream()
                .limit(8)
                .toList();

        Map<String, Object> estadisticas = new LinkedHashMap<>();

        estadisticas.put("ventasTotales", ventasTotales);
        estadisticas.put("totalPedidos", pedidos.size());
        estadisticas.put("pedidosPendientes", pedidosPendientes);
        estadisticas.put("pedidosEntregados", pedidosEntregados);
        estadisticas.put("totalProductosVendidos", totalProductosVendidos);
        estadisticas.put("productosMasVendidos", productosMasVendidos);
        estadisticas.put("pedidosRecientes", pedidosRecientes);

        return estadisticas;
    }
}
