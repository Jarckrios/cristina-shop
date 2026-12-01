package com.cristinashop.service;

import com.cristinashop.model.DetallePedido;
import com.cristinashop.model.Pedido;
import com.cristinashop.model.Producto;
import com.cristinashop.model.Usuario;
import com.cristinashop.model.Cupon;

import com.cristinashop.repository.PedidoRepository;
import com.cristinashop.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PedidoService {

    private static final BigDecimal PORCENTAJE_IVA =
            new BigDecimal("0.15");

    private static final BigDecimal ENVIO_NORMAL =
            new BigDecimal("0.00");

    private static final BigDecimal ENVIO_EXPRESS =
            new BigDecimal("5.00");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final CuponService cuponService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            CuponService cuponService) {

        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.cuponService = cuponService;
    }

    @Transactional
    public Pedido crearPedido(
            Pedido pedido,
            Map<Long, Integer> cantidades,
            Usuario usuario) {

        validarDatosEntrega(pedido);

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Debes iniciar sesión para realizar una compra.");
        }

        if (cantidades == null || cantidades.isEmpty()) {
            throw new IllegalArgumentException(
                    "El carrito está vacío.");
        }

        String tipoEnvio = pedido.getTipoEnvio();

        if (tipoEnvio == null || tipoEnvio.isBlank()) {
            tipoEnvio = "NORMAL";
        }

        tipoEnvio = tipoEnvio.trim().toUpperCase();

        BigDecimal costoEnvio;

        if ("NORMAL".equals(tipoEnvio)) {
            costoEnvio = ENVIO_NORMAL;
        } else if ("EXPRESS".equals(tipoEnvio)) {
            costoEnvio = ENVIO_EXPRESS;
        } else {
            throw new IllegalArgumentException(
                    "El tipo de envío seleccionado no es válido.");
        }

        String codigoCupon = pedido.getCodigoCupon();

        // Conservar valores de pago asignados en CheckoutController
        String metodoPago = (pedido.getMetodoPago() != null && !pedido.getMetodoPago().isBlank())
                ? pedido.getMetodoPago().trim().toUpperCase()
                : "TARJETA";
        String estadoPago = (pedido.getEstadoPago() != null && !pedido.getEstadoPago().isBlank())
                ? pedido.getEstadoPago().trim().toUpperCase()
                : "PENDIENTE";

        pedido.setUsuario(usuario);
        pedido.setTipoEnvio(tipoEnvio);
        pedido.setMetodoPago(metodoPago);
        pedido.setEstadoPago(estadoPago);
        pedido.setSubtotal(BigDecimal.ZERO);
        pedido.setIva(BigDecimal.ZERO);
        pedido.setDescuento(BigDecimal.ZERO);
        pedido.setCodigoCupon(null);
        pedido.setCostoEnvio(costoEnvio);
        pedido.setTotal(BigDecimal.ZERO);

        // Si ya pagó con Tarjeta o PayPhone, el pedido pasa directo a CONFIRMADO
        if ("PAGADO".equals(estadoPago)) {
            pedido.setEstado("CONFIRMADO");
        } else {
            pedido.setEstado("PENDIENTE");
        }

        BigDecimal subtotalGeneral = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {

            Long productoId = entrada.getKey();
            Integer cantidad = entrada.getValue();

            if (productoId == null || cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException(
                        "Hay productos con cantidades inválidas.");
            }

            Producto producto = productoRepository
                    .findById(productoId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Uno de los productos no existe."));

            if (!producto.isActivo()) {
                throw new IllegalArgumentException(
                        "El producto " + producto.getNombre()
                                + " ya no está disponible.");
            }

            if (producto.getStock() < cantidad) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para: "
                                + producto.getNombre()
                                + ". Disponibles: "
                                + producto.getStock());
            }

            BigDecimal precioReal = producto.getPrecio();

            BigDecimal subtotalProducto = precioReal.multiply(
                    BigDecimal.valueOf(cantidad))
                    .setScale(2, RoundingMode.HALF_UP);

            DetallePedido detalle = new DetallePedido();

            detalle.setProductoId(producto.getId());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(precioReal);
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(subtotalProducto);

            pedido.agregarDetalle(detalle);

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            subtotalGeneral = subtotalGeneral.add(subtotalProducto);
        }

        // Validar el cupón desde el servidor.
        BigDecimal descuento = BigDecimal.ZERO;
        String codigoAplicado = null;

        if (codigoCupon != null && !codigoCupon.isBlank()) {

            Cupon cupon = cuponService.validarCupon(codigoCupon);

            descuento = cuponService.calcularDescuento(
                    subtotalGeneral, cupon);

            codigoAplicado = cupon.getCodigo();

            // Registrar el uso del cupón.
            cuponService.registrarUso(codigoAplicado);
        }

        // El IVA se calcula después del descuento.
        BigDecimal baseImponible = subtotalGeneral.subtract(descuento);

        BigDecimal iva = baseImponible
                .multiply(PORCENTAJE_IVA)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = baseImponible
                .add(iva)
                .add(costoEnvio)
                .setScale(2, RoundingMode.HALF_UP);

        pedido.setSubtotal(
                subtotalGeneral.setScale(2, RoundingMode.HALF_UP));

        pedido.setIva(iva);
        pedido.setDescuento(descuento);
        pedido.setCodigoCupon(codigoAplicado);
        pedido.setCostoEnvio(costoEnvio);
        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void aprobarPagoTransferencia(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        pedido.setEstadoPago("PAGADO");
        pedido.setFechaPago(LocalDateTime.now());

        if ("PENDIENTE".equals(pedido.getEstado())) {
            pedido.setEstado("CONFIRMADO");
        }

        pedidoRepository.save(pedido);
    }

    private void validarDatosEntrega(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Los datos del pedido son obligatorios.");
        }

        if (estaVacio(pedido.getNombres())
                || estaVacio(pedido.getApellidos())
                || estaVacio(pedido.getEmail())
                || estaVacio(pedido.getTelefono())
                || estaVacio(pedido.getProvincia())
                || estaVacio(pedido.getCiudad())
                || estaVacio(pedido.getDireccion())) {

            throw new IllegalArgumentException(
                    "Completa todos los datos obligatorios de entrega.");
        }

        pedido.setNombres(pedido.getNombres().trim());
        pedido.setApellidos(pedido.getApellidos().trim());
        pedido.setEmail(pedido.getEmail().trim());
        pedido.setTelefono(pedido.getTelefono().trim());
        pedido.setProvincia(pedido.getProvincia().trim());
        pedido.setCiudad(pedido.getCiudad().trim());
        pedido.setDireccion(pedido.getDireccion().trim());

        if (pedido.getReferencia() != null) {
            pedido.setReferencia(pedido.getReferencia().trim());
        }
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}