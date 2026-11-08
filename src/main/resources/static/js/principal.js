document.addEventListener("DOMContentLoaded", () => {

    const buscador = document.getElementById("busqueda");
    const botonBuscar = document.getElementById("btnBuscar");
    const productos = document.querySelectorAll(".producto");
    const sinResultados = document.getElementById("sinResultados");
    const contador = document.getElementById("contadorCarrito");

    const CLAVE_CARRITO = "cristinaCarrito";

    // NOTIFICACIONES TOAST
    function mostrarToast(titulo, mensaje, tipo = "success", mostrarBoton = false) {

        let contenedor = document.getElementById("toastContainer");

        if (!contenedor) {
            contenedor = document.createElement("div");
            contenedor.id = "toastContainer";
            contenedor.className = "toast-container";
            document.body.appendChild(contenedor);
        }

        const toast = document.createElement("div");
        toast.className = `toast toast-${tipo}`;

        const icono = tipo === "success" ? "✓" : "!";
        
        const contenido = document.createElement("div");
        contenido.className = "toast-contenido";

        const iconoElemento = document.createElement("div");
        iconoElemento.className = "toast-icono";
        iconoElemento.textContent = icono;

        const textos = document.createElement("div");

        const tituloElemento = document.createElement("strong");
        tituloElemento.textContent = titulo;

        const mensajeElemento = document.createElement("p");
        mensajeElemento.textContent = mensaje;

        textos.append(tituloElemento, mensajeElemento);
        contenido.append(iconoElemento, textos);

        const cerrar = document.createElement("button");
        cerrar.type = "button";
        cerrar.className = "toast-cerrar";
        cerrar.textContent = "×";
        cerrar.setAttribute("aria-label", "Cerrar notificación");

        cerrar.addEventListener("click", () => {
            toast.classList.add("toast-salir");
            setTimeout(() => toast.remove(), 300);
        });

        toast.append(contenido);

        if (mostrarBoton) {
            const acciones = document.createElement("div");
            acciones.className = "toast-acciones";

            const verCarrito = document.createElement("button");
            verCarrito.type = "button";
            verCarrito.textContent = "Ver carrito →";

            verCarrito.addEventListener("click", () => {
                window.location.href = "/carrito";
            });

            acciones.appendChild(verCarrito);
            toast.appendChild(acciones);
        }

        toast.appendChild(cerrar);
        contenedor.appendChild(toast);

        setTimeout(() => {
            if (!toast.isConnected) return;

            toast.classList.add("toast-salir");

            setTimeout(() => toast.remove(), 300);
        }, 4000);
    }

    // CARGAR Y VALIDAR CARRITO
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

    // ACTUALIZAR CONTADOR
    function actualizarContador() {
        const cantidad = carrito.reduce(
            (total, producto) => total + producto.cantidad,
            0
        );

        if (contador) {
            contador.textContent = cantidad;
        }
    }

    // BUSCADOR
    function buscarProductos() {
        if (!buscador) return;

        const texto = buscador.value.toLowerCase().trim();
        let encontrados = 0;

        productos.forEach(producto => {
            const nombre =
                producto.dataset.nombre?.toLowerCase() || "";

            const categoria =
                producto.dataset.categoria?.toLowerCase() || "";

            const coincide =
                nombre.includes(texto) ||
                categoria.includes(texto);

            producto.style.display = coincide ? "" : "none";

            if (coincide) encontrados++;
        });

        if (sinResultados) {
            sinResultados.hidden = encontrados !== 0;
        }
    }

    if (botonBuscar) {
        botonBuscar.addEventListener("click", buscarProductos);
    }

    if (buscador) {
        buscador.addEventListener("input", buscarProductos);
    }

    // AGREGAR PRODUCTOS
    productos.forEach(producto => {

        const boton = producto.querySelector(".boton-carrito");

        if (!boton) return;

        boton.addEventListener("click", () => {

            const id = Number(producto.dataset.id);
            const nombre = producto.dataset.nombre?.trim();
            const categoria = producto.dataset.categoria || "";

            const textoPrecio =
                producto.querySelector(".precio")?.textContent || "";

            const precio = Number(
                textoPrecio.replace(/[^\d.,]/g, "").replace(",", ".")
            );

            const stock = Number(producto.dataset.stock);
            const imagen = producto.querySelector("img")?.src || "";

            if (
                !Number.isInteger(id) ||
                id <= 0 ||
                !nombre ||
                !Number.isFinite(precio) ||
                precio <= 0 ||
                !Number.isFinite(stock) ||
                stock <= 0
            ) {
                mostrarToast(
                    "No se pudo agregar",
                    "Este producto tiene información incompleta.",
                    "error"
                );
                return;
            }

            const existente = carrito.find(
                item => Number(item.id) === id
            );

            if (existente) {

                if (existente.cantidad >= stock) {
                    mostrarToast(
                        "Stock insuficiente",
                        "No hay más unidades disponibles.",
                        "error"
                    );
                    return;
                }

                existente.cantidad++;

            } else {

                carrito.push({
                    id: id,
                    nombre: nombre,
                    categoria: categoria,
                    precio: precio,
                    imagen: imagen,
                    cantidad: 1,
                    stock: stock
                });
            }

            guardarCarrito();
            actualizarContador();

            mostrarToast(
                "¡Producto agregado!",
                nombre + " se agregó correctamente a tu carrito.",
                "success",
                true
            );
        });
    });

    guardarCarrito();
    actualizarContador();

});