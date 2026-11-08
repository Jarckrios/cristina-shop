
document.addEventListener("DOMContentLoaded", () => {

    const buscador = document.getElementById("busqueda");
    const botonBuscar = document.getElementById("btnBuscar");
    const productos = document.querySelectorAll(".producto");
    const sinResultados = document.getElementById("sinResultados");
    const contador = document.getElementById("contadorCarrito");
    const filtroActual = document.getElementById("filtroActual");

    const categorias = document.querySelectorAll(
        ".categoria[data-categorias]"
    );

    const CLAVE_CARRITO = "cristinaCarrito";

    // FILTRO ACTIVO
    let categoriaSeleccionada = [];

    let nombreCategoriaSeleccionada = "";

    // NORMALIZAR TEXTO
    // Permite buscar sin importar mayúsculas ni tildes.
    function normalizarTexto(texto) {
        return String(texto || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();
    }

    // NOTIFICACIONES TOAST
    function mostrarToast(
        titulo,
        mensaje,
        tipo = "success",
        mostrarBoton = false
    ) {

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
        cerrar.setAttribute(
            "aria-label",
            "Cerrar notificación"
        );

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

    // ACTUALIZAR CONTADOR DEL CARRITO
    function actualizarContador() {

        const cantidad = carrito.reduce(
            (total, producto) => total + producto.cantidad,
            0
        );

        if (contador) {
            contador.textContent = cantidad;
        }
    }

    // =====================================
    // FILTRO DE CATEGORÍAS Y BUSCADOR
    // =====================================

    function aplicarFiltros() {

        const texto = normalizarTexto(
            buscador ? buscador.value : ""
        );

        let encontrados = 0;

        productos.forEach(producto => {

            const nombre = normalizarTexto(
                producto.dataset.nombre
            );

            const categoria = normalizarTexto(
                producto.dataset.categoria
            );

            const contenido = normalizarTexto(
                producto.textContent
            );

            // COMPROBAR CATEGORÍA
            const coincideCategoria =
                categoriaSeleccionada.length === 0 ||
                categoriaSeleccionada.some(cat =>
                    normalizarTexto(cat) === categoria
                );

            // COMPROBAR BÚSQUEDA
            const coincideBusqueda =
                texto === "" ||
                nombre.includes(texto) ||
                categoria.includes(texto) ||
                contenido.includes(texto);

            // MOSTRAR U OCULTAR PRODUCTO
            const mostrar =
                coincideCategoria && coincideBusqueda;

            producto.style.display = mostrar ? "" : "none";

            if (mostrar) {
                encontrados++;
            }
        });

        // MENSAJE CUANDO NO HAY RESULTADOS
        if (sinResultados) {

            sinResultados.hidden =
                encontrados !== 0 || productos.length === 0;
        }

        // ACTUALIZAR TEXTO DEL FILTRO
        if (filtroActual) {

            const hayCategoria =
                categoriaSeleccionada.length > 0;

            const hayBusqueda = texto !== "";

            if (hayCategoria && hayBusqueda) {

                filtroActual.textContent =
                    `Categoría: ${nombreCategoriaSeleccionada} | Búsqueda: ${buscador.value.trim()} | Productos: ${encontrados}`;

                filtroActual.hidden = false;

            } else if (hayCategoria) {

                filtroActual.textContent =
                    `Categoría seleccionada: ${nombreCategoriaSeleccionada} | Productos encontrados: ${encontrados}`;

                filtroActual.hidden = false;

            } else if (hayBusqueda) {

                filtroActual.textContent =
                    `Resultados para "${buscador.value.trim()}": ${encontrados}`;

                filtroActual.hidden = false;

            } else {

                filtroActual.textContent = "";
                filtroActual.hidden = true;

            }
        }
    }

    // SELECCIONAR UNA CATEGORÍA
    categorias.forEach(boton => {

        boton.addEventListener("click", event => {

            event.preventDefault();

            const valores = boton.dataset.categorias || "";

            // QUITAR ESTADO ACTIVO DE TODAS
            categorias.forEach(categoria => {
                categoria.classList.remove("activa");
            });

            // ACTIVAR LA CATEGORÍA SELECCIONADA
            boton.classList.add("activa");

            // VER TODOS
            if (valores.trim() === "") {

                categoriaSeleccionada = [];
                nombreCategoriaSeleccionada = "";

                if (buscador) {
                    buscador.value = "";
                }

            } else {

                categoriaSeleccionada = valores
                    .split("|")
                    .map(valor => valor.trim())
                    .filter(valor => valor !== "");

                nombreCategoriaSeleccionada =
                    boton.querySelector("span:last-child")
                        ?.textContent.trim() || "Categoría";
            }

            aplicarFiltros();

            // DESPLAZARSE HASTA LOS PRODUCTOS
            const seccionProductos =
                document.getElementById("productos");

            if (seccionProductos) {

                seccionProductos.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });
            }
        });
    });

    // BUSCAR PRODUCTOS
    if (botonBuscar) {

        botonBuscar.addEventListener("click", () => {

            aplicarFiltros();

            const seccionProductos =
                document.getElementById("productos");

            if (seccionProductos) {

                seccionProductos.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });
            }
        });
    }

    // BUSCAR MIENTRAS SE ESCRIBE
    if (buscador) {

        buscador.addEventListener("input", () => {
            aplicarFiltros();
        });

        // BUSCAR AL PRESIONAR ENTER
        buscador.addEventListener("keydown", event => {

            if (event.key === "Enter") {

                event.preventDefault();

                aplicarFiltros();

                const seccionProductos =
                    document.getElementById("productos");

                if (seccionProductos) {

                    seccionProductos.scrollIntoView({
                        behavior: "smooth",
                        block: "start"
                    });
                }
            }
        });
    }

    // =====================================
    // AGREGAR PRODUCTOS AL CARRITO
    // =====================================

    productos.forEach(producto => {

        const boton = producto.querySelector(".boton-carrito");

        if (!boton) return;

        boton.addEventListener("click", () => {

            const id = Number(producto.dataset.id);

            const nombre =
                producto.dataset.nombre?.trim();

            const categoria =
                producto.dataset.categoria || "";

            const textoPrecio =
                producto.querySelector(".precio")?.textContent || "";

            const precio = Number(
                textoPrecio
                    .replace(/[^\d.,]/g, "")
                    .replace(",", ".")
            );

            const stock = Number(producto.dataset.stock);

            const imagen =
                producto.querySelector("img")?.src || "";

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

    // INICIALIZAR
    aplicarFiltros();

    guardarCarrito();
    actualizarContador();

});
