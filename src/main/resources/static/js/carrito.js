
document.addEventListener("DOMContentLoaded", () => {

    const listaCarrito = document.getElementById("listaCarrito");
    const carritoVacio = document.getElementById("carritoVacio");
    const carritoContenido = document.getElementById("carritoContenido");

    const cantidadResumen = document.getElementById("cantidadResumen");
    const subtotalCarrito = document.getElementById("subtotalCarrito");
    const ivaCarrito = document.getElementById("ivaCarrito");
    const descuentoCarrito = document.getElementById("descuentoCarrito");
    const envioCarrito = document.getElementById("envioCarrito");
    const totalCarrito = document.getElementById("totalCarrito");

    const envioNormal = document.getElementById("envioNormal");
    const envioExpress = document.getElementById("envioExpress");

    const vaciarCarrito = document.getElementById("vaciarCarrito");
    const btnComprar = document.getElementById("btnComprar");
    const mensajeCarrito = document.getElementById("mensajeCarrito");

    const CLAVE_CARRITO = "cristinaCarrito";
    const CLAVE_TIPO_ENVIO = "cristinaTipoEnvio";
    const CLAVE_CUPON = "cristinaCupon";

    const PORCENTAJE_IVA = 0.15;
    const COSTO_ENVIO_EXPRESS = 5.00;

    // Elementos del cupón.
    const inputCupon = document.getElementById("codigoCupon");
    const btnAplicarCupon = document.getElementById("btnAplicarCupon");
    const btnQuitarCupon = document.getElementById("btnQuitarCupon");
    const mensajeCupon = document.getElementById("mensajeCupon");
    const cuponAplicado = document.getElementById("cuponAplicado");

    let porcentajeDescuento = 0;
    let codigoAplicado = localStorage.getItem(CLAVE_CUPON) || "";
    let validandoCupon = false;

    function cargarCarrito() {
        try {
            const datos = JSON.parse(
                localStorage.getItem(CLAVE_CARRITO)
            );

            if (!Array.isArray(datos)) return [];

            return datos.filter(item =>
                item &&
                Number.isInteger(Number(item.id)) &&
                Number(item.id) > 0 &&
                Number(item.cantidad) > 0 &&
                Number.isFinite(Number(item.precio)) &&
                Number(item.precio) > 0
            ).map(item => ({
                id: Number(item.id),
                nombre: item.nombre || "Producto",
                categoria: item.categoria || "",
                precio: Number(item.precio),
                imagen: item.imagen || "",
                cantidad: Number(item.cantidad),
                stock: Math.max(
                    Number(item.stock) || Number(item.cantidad),
                    Number(item.cantidad)
                )
            }));

        } catch (error) {
            return [];
        }
    }

    let carrito = cargarCarrito();

    function guardarCarrito() {
        localStorage.setItem(
            CLAVE_CARRITO,
            JSON.stringify(carrito)
        );
    }

    function dinero(valor) {
        return "$" + Number(valor).toFixed(2);
    }

    function obtenerTipoEnvio() {
        return envioExpress && envioExpress.checked
            ? "EXPRESS"
            : "NORMAL";
    }

    function obtenerCostoEnvio() {
        return obtenerTipoEnvio() === "EXPRESS"
            ? COSTO_ENVIO_EXPRESS
            : 0;
    }

    function guardarTipoEnvio() {
        localStorage.setItem(
            CLAVE_TIPO_ENVIO,
            obtenerTipoEnvio()
        );
    }

    function cargarTipoEnvio() {

        const tipoGuardado = localStorage.getItem(CLAVE_TIPO_ENVIO);

        if (tipoGuardado === "EXPRESS") {
            if (envioExpress) envioExpress.checked = true;
            if (envioNormal) envioNormal.checked = false;
        } else {
            if (envioNormal) envioNormal.checked = true;
            if (envioExpress) envioExpress.checked = false;
        }
    }

    function mostrarMensaje(mensaje) {
        if (!mensajeCarrito) return;

        mensajeCarrito.textContent = mensaje;
        mensajeCarrito.hidden = false;
    }

    function ocultarMensaje() {
        if (!mensajeCarrito) return;

        mensajeCarrito.hidden = true;
        mensajeCarrito.textContent = "";
    }

    function mostrarMensajeCupon(mensaje, correcto = false) {

        if (!mensajeCupon) return;

        mensajeCupon.textContent = mensaje;
        mensajeCupon.className = correcto
            ? "mensaje-cupon correcto"
            : "mensaje-cupon error";
    }

    function actualizarContador() {

        const contador = document.getElementById("contadorCarrito");

        if (contador) {
            contador.textContent = carrito.reduce(
                (total, item) => total + item.cantidad,
                0
            );
        }
    }

    function calcularSubtotal() {
        return carrito.reduce(
            (total, producto) =>
                total + producto.precio * producto.cantidad,
            0
        );
    }

    function calcularDescuento(subtotal) {

        return subtotal * (porcentajeDescuento / 100);
    }

    function actualizarResumen(subtotal, cantidadTotal) {

        const descuento = calcularDescuento(subtotal);

        // El IVA se calcula después de aplicar el descuento.
        const baseImponible = Math.max(0, subtotal - descuento);

        const iva = baseImponible * PORCENTAJE_IVA;
        const envio = obtenerCostoEnvio();

        const total = baseImponible + iva + envio;

        if (cantidadResumen) {
            cantidadResumen.textContent = cantidadTotal;
        }

        if (subtotalCarrito) {
            subtotalCarrito.textContent = dinero(subtotal);
        }

        if (ivaCarrito) {
            ivaCarrito.textContent = dinero(iva);
        }

        if (descuentoCarrito) {
            descuentoCarrito.textContent = dinero(descuento);
        }

        if (envioCarrito) {
            envioCarrito.textContent = envio === 0
                ? "Gratis"
                : dinero(envio);
        }

        if (totalCarrito) {
            totalCarrito.textContent = dinero(total);
        }
    }

    function actualizarVistaCupon() {

        if (inputCupon) {
            inputCupon.value = codigoAplicado;
        }

        if (cuponAplicado) {
            cuponAplicado.hidden = !codigoAplicado;
            cuponAplicado.textContent = codigoAplicado
                ? "Cupón aplicado: " + codigoAplicado +
                  " (" + porcentajeDescuento + "%)"
                : "";
        }

        if (btnAplicarCupon) {
            btnAplicarCupon.hidden = !!codigoAplicado;
        }

        if (btnQuitarCupon) {
            btnQuitarCupon.hidden = !codigoAplicado;
        }
    }

    async function validarCuponGuardado() {

        if (!codigoAplicado) {
            porcentajeDescuento = 0;
            actualizarVistaCupon();
            return;
        }

        try {

            const respuesta = await fetch(
                "/cupones/validar?codigo=" +
                encodeURIComponent(codigoAplicado)
            );

            const datos = await respuesta.json();

            if (!respuesta.ok || !datos.valido) {

                localStorage.removeItem(CLAVE_CUPON);

                codigoAplicado = "";
                porcentajeDescuento = 0;

                mostrarMensajeCupon(
                    datos.mensaje || "El cupón ya no es válido."
                );

            } else {

                codigoAplicado = datos.codigo;
                porcentajeDescuento = Number(datos.porcentaje);

                localStorage.setItem(CLAVE_CUPON, codigoAplicado);

                mostrarMensajeCupon(
                    "¡Cupón aplicado correctamente! " +
                    porcentajeDescuento + "% de descuento.",
                    true
                );
            }

        } catch (error) {

            porcentajeDescuento = 0;

            mostrarMensajeCupon(
                "No se pudo comprobar el cupón. Comprueba tu conexión."
            );
        }

        actualizarVistaCupon();
        renderizarCarrito();
    }

    async function aplicarCupon() {

        if (validandoCupon) return;

        const codigo = inputCupon
            ? inputCupon.value.trim().toUpperCase()
            : "";

        if (!codigo) {
            mostrarMensajeCupon("Escribe un código de cupón.");
            return;
        }

        if (carrito.length === 0) {
            mostrarMensajeCupon("Agrega productos antes de aplicar un cupón.");
            return;
        }

        validandoCupon = true;

        if (btnAplicarCupon) {
            btnAplicarCupon.disabled = true;
            btnAplicarCupon.textContent = "Validando...";
        }

        try {

            const respuesta = await fetch(
                "/cupones/validar?codigo=" +
                encodeURIComponent(codigo)
            );

            const datos = await respuesta.json();

            if (!respuesta.ok || !datos.valido) {
                throw new Error(
                    datos.mensaje || "No se pudo aplicar el cupón."
                );
            }

            codigoAplicado = datos.codigo;
            porcentajeDescuento = Number(datos.porcentaje);

            localStorage.setItem(CLAVE_CUPON, codigoAplicado);

            mostrarMensajeCupon(
                "¡Cupón aplicado! Obtienes " +
                porcentajeDescuento + "% de descuento.",
                true
            );

            actualizarVistaCupon();
            renderizarCarrito();

        } catch (error) {

            mostrarMensajeCupon(error.message);

        } finally {

            validandoCupon = false;

            if (btnAplicarCupon) {
                btnAplicarCupon.disabled = false;
                btnAplicarCupon.textContent = "Aplicar cupón";
            }
        }
    }

    function quitarCupon() {

        localStorage.removeItem(CLAVE_CUPON);

        codigoAplicado = "";
        porcentajeDescuento = 0;

        if (inputCupon) {
            inputCupon.value = "";
        }

        mostrarMensajeCupon("Se eliminó el cupón.");

        actualizarVistaCupon();
        renderizarCarrito();
    }

    function renderizarCarrito() {

        if (!listaCarrito) return;

        listaCarrito.innerHTML = "";
        ocultarMensaje();

        if (carrito.length === 0) {

            if (carritoVacio) carritoVacio.hidden = false;
            if (carritoContenido) carritoContenido.hidden = true;

            actualizarResumen(0, 0);
            actualizarContador();

            return;
        }

        if (carritoVacio) carritoVacio.hidden = true;
        if (carritoContenido) carritoContenido.hidden = false;

        let subtotal = 0;
        let cantidadTotal = 0;

        carrito.forEach((producto, indice) => {

            const cantidad = Number(producto.cantidad);
            const precio = Number(producto.precio);
            const stock = Number(producto.stock);

            const totalProducto = precio * cantidad;

            subtotal += totalProducto;
            cantidadTotal += cantidad;

            const articulo = document.createElement("article");
            articulo.className = "item-carrito";

            const imagen = document.createElement("img");
            imagen.src = producto.imagen || "";
            imagen.alt = producto.nombre;

            imagen.addEventListener("error", () => {
                imagen.style.visibility = "hidden";
            });

            const informacion = document.createElement("div");

            const nombre = document.createElement("h3");
            nombre.textContent = producto.nombre;

            const categoria = document.createElement("p");
            categoria.textContent = producto.categoria;

            const precioTexto = document.createElement("p");
            precioTexto.className = "item-precio";
            precioTexto.textContent = dinero(precio);

            const controles = document.createElement("div");
            controles.className = "cantidad-controles";

            const disminuir = document.createElement("button");
            disminuir.type = "button";
            disminuir.textContent = "−";

            disminuir.addEventListener("click", () => {
                cambiarCantidad(indice, -1);
            });

            const cantidadTexto = document.createElement("span");
            cantidadTexto.textContent = cantidad;

            const aumentar = document.createElement("button");
            aumentar.type = "button";
            aumentar.textContent = "+";
            aumentar.disabled = cantidad >= stock;

            aumentar.addEventListener("click", () => {
                cambiarCantidad(indice, 1);
            });

            controles.append(
                disminuir,
                cantidadTexto,
                aumentar
            );

            const eliminar = document.createElement("button");
            eliminar.type = "button";
            eliminar.className = "eliminar-item";
            eliminar.textContent = "Eliminar producto";

            eliminar.addEventListener("click", () => {
                eliminarProducto(indice);
            });

            informacion.append(
                nombre,
                categoria,
                precioTexto,
                controles,
                eliminar
            );

            const total = document.createElement("div");
            total.className = "item-total";

            const totalTexto = document.createElement("strong");
            totalTexto.textContent = dinero(totalProducto);

            total.appendChild(totalTexto);

            articulo.append(imagen, informacion, total);
            listaCarrito.appendChild(articulo);
        });

        actualizarResumen(subtotal, cantidadTotal);
        actualizarContador();
    }

    function cambiarCantidad(indice, cambio) {

        const producto = carrito[indice];

        if (!producto) return;

        const nuevaCantidad = producto.cantidad + cambio;

        if (nuevaCantidad <= 0) {
            eliminarProducto(indice);
            return;
        }

        if (nuevaCantidad > producto.stock) {
            mostrarMensaje("No hay suficientes unidades disponibles.");
            return;
        }

        producto.cantidad = nuevaCantidad;

        guardarCarrito();
        renderizarCarrito();
    }

    function eliminarProducto(indice) {

        carrito.splice(indice, 1);

        guardarCarrito();

        renderizarCarrito();
    }

    if (btnAplicarCupon) {
        btnAplicarCupon.addEventListener("click", aplicarCupon);
    }

    if (inputCupon) {
        inputCupon.addEventListener("keydown", event => {

            if (event.key === "Enter") {
                event.preventDefault();
                aplicarCupon();
            }
        });
    }

    if (btnQuitarCupon) {
        btnQuitarCupon.addEventListener("click", quitarCupon);
    }

    if (envioNormal) {
        envioNormal.addEventListener("change", () => {
            guardarTipoEnvio();
            renderizarCarrito();
        });
    }

    if (envioExpress) {
        envioExpress.addEventListener("change", () => {
            guardarTipoEnvio();
            renderizarCarrito();
        });
    }

    if (vaciarCarrito) {
        vaciarCarrito.addEventListener("click", () => {

            if (!confirm("¿Deseas vaciar todo tu carrito?")) {
                return;
            }

            carrito = [];

            guardarCarrito();

            quitarCupon();

            renderizarCarrito();
        });
    }

    if (btnComprar) {
        btnComprar.addEventListener("click", () => {

            if (carrito.length === 0) {
                mostrarMensaje("Tu carrito está vacío.");
                return;
            }

            guardarTipoEnvio();

            window.location.href = "/checkout";
        });
    }

    cargarTipoEnvio();

    guardarCarrito();

    actualizarVistaCupon();

    renderizarCarrito();

    validarCuponGuardado();

});
