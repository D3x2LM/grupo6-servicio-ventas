"use strict";

/* Panel web que consume la API REST del servicio (mismo servidor, ruta /api). */
const API = "/api";

/* Textos de la interfaz en español e inglés (i18n del frontend).
   Los mensajes de error los traduce el servidor según la cabecera Accept-Language. */
const TEXTOS = {
  es: {
    titulo: "Panel de ventas e IGV", conectando: "Conectando con la API…", idioma: "Idioma",
    tabIgv: "Calcular IGV", tabVenta: "Registrar venta", tabVentas: "Ventas", tabUsuarios: "Usuarios",
    tituloIgv: "Calcular IGV de varios productos",
    ayudaIgv: "Agrega los productos y obtén el subtotal, el IGV (18 %) y el total.",
    producto: "Producto", cantidad: "Cantidad", precio: "Precio unitario (S/)", acciones: "Acciones",
    agregarProducto: "+ Agregar producto", calcular: "Calcular", quitar: "Quitar producto",
    tituloVenta: "Registrar una venta", cliente: "Nombre del cliente", ruc: "RUC (11 dígitos)",
    registrar: "Registrar venta", tituloVentas: "Ventas registradas", actualizar: "Actualizar",
    sinVentas: "Aún no hay ventas registradas.", tituloUsuarios: "Usuarios", nombre: "Nombre",
    apellido: "Apellido", edad: "Edad", registrarUsuario: "Registrar usuario", anios: "años",
    ventaOk: "Venta registrada con el id", usuarioOk: "Usuario registrado", sinConexion: "No se pudo conectar con la API.",
    pie: "Grupo 6 · UD Implementación de soluciones para plataformas web · CERTUS"
  },
  en: {
    titulo: "Sales and VAT (IGV) dashboard", conectando: "Connecting to the API…", idioma: "Language",
    tabIgv: "Calculate VAT", tabVenta: "Register sale", tabVentas: "Sales", tabUsuarios: "Users",
    tituloIgv: "Calculate VAT for several products",
    ayudaIgv: "Add the products to get the subtotal, the VAT (18%) and the total.",
    producto: "Product", cantidad: "Quantity", precio: "Unit price (S/)", acciones: "Actions",
    agregarProducto: "+ Add product", calcular: "Calculate", quitar: "Remove product",
    tituloVenta: "Register a sale", cliente: "Customer name", ruc: "RUC (11 digits)",
    registrar: "Register sale", tituloVentas: "Registered sales", actualizar: "Refresh",
    sinVentas: "There are no sales yet.", tituloUsuarios: "Users", nombre: "First name",
    apellido: "Last name", edad: "Age", registrarUsuario: "Register user", anios: "years old",
    ventaOk: "Sale registered with id", usuarioOk: "User registered", sinConexion: "Could not connect to the API.",
    pie: "Group 6 · Web platform solutions course · CERTUS"
  }
};

let idioma = (() => {
  try {
    const guardado = localStorage.getItem("idioma");
    if (guardado === "es" || guardado === "en") return guardado;
  } catch { /* almacenamiento no disponible */ }
  return navigator.language && navigator.language.startsWith("en") ? "en" : "es";
})();

const $ = (id) => document.getElementById(id);
const t = (clave) => TEXTOS[idioma][clave] || clave;
const dinero = (valor) =>
  new Intl.NumberFormat(idioma === "en" ? "en-US" : "es-PE", { style: "currency", currency: "PEN" }).format(Number(valor));

/* ---------- Comunicación con la API ---------- */
async function llamarApi(ruta, opciones = {}) {
  const respuesta = await fetch(API + ruta, {
    ...opciones,
    headers: { "Content-Type": "application/json", "Accept-Language": idioma, ...(opciones.headers || {}) }
  });
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    const error = new Error((datos && datos.mensaje) || `HTTP ${respuesta.status}`);
    error.datos = datos;
    throw error;
  }
  return datos;
}

function mostrarError(id, error) {
  const caja = $(id);
  caja.replaceChildren();
  const titulo = document.createElement("strong");
  titulo.textContent = error.datos ? error.datos.mensaje : t("sinConexion");
  caja.appendChild(titulo);
  if (error.datos && Array.isArray(error.datos.detalles) && error.datos.detalles.length) {
    const lista = document.createElement("ul");
    error.datos.detalles.forEach((detalle) => {
      const item = document.createElement("li");
      item.textContent = detalle;
      lista.appendChild(item);
    });
    caja.appendChild(lista);
  }
  caja.classList.remove("hidden");
}

function ocultar(id) {
  $(id).classList.add("hidden");
}

let temporizador;
function aviso(texto) {
  const toast = $("toast");
  toast.textContent = texto;
  toast.classList.remove("hidden");
  clearTimeout(temporizador);
  temporizador = setTimeout(() => toast.classList.add("hidden"), 3000);
}

function mostrarMontos(id, montos) {
  const caja = $(id);
  caja.replaceChildren(
    ...[["Subtotal", montos.subtotal, ""], ["IGV", montos.igv, ""], ["Total", montos.total, "total"]].map(
      ([etiqueta, valor, clase]) => {
        const dato = document.createElement("div");
        dato.className = `dato ${clase}`;
        const span = document.createElement("span");
        span.textContent = etiqueta;
        const strong = document.createElement("strong");
        strong.textContent = dinero(valor);
        dato.append(span, strong);
        return dato;
      }
    )
  );
  caja.classList.remove("hidden");
}

/* ---------- Idioma ---------- */
function aplicarIdioma() {
  document.documentElement.lang = idioma;
  $("idioma").value = idioma;
  document.querySelectorAll("[data-i18n]").forEach((el) => {
    el.textContent = t(el.dataset.i18n);
  });
  document.querySelectorAll(".quitar").forEach((b) => b.setAttribute("aria-label", t("quitar")));
  cargarEstado();
  if (!$("panel-ventas").classList.contains("hidden")) cargarVentas();
}

async function cargarEstado() {
  const estado = $("api-estado");
  try {
    const info = await llamarApi("/info");
    estado.textContent = `${info.mensaje} · v${info.version}`;
    estado.className = "estado ok";
  } catch {
    estado.textContent = t("sinConexion");
    estado.className = "estado mal";
  }
}

/* ---------- Calcular IGV ---------- */
function agregarFila(nombre = "", cantidad = 1, precio = "") {
  const fila = document.createElement("tr");
  fila.innerHTML = `
    <td><input class="p-nombre" maxlength="100" aria-label="${t("producto")}" /></td>
    <td><input class="p-cantidad" type="number" min="1" step="1" aria-label="${t("cantidad")}" /></td>
    <td><input class="p-precio" type="number" min="0" step="0.01" aria-label="${t("precio")}" /></td>
    <td><button type="button" class="btn-icono quitar" aria-label="${t("quitar")}">✕</button></td>`;
  fila.querySelector(".p-nombre").value = nombre;
  fila.querySelector(".p-cantidad").value = cantidad;
  fila.querySelector(".p-precio").value = precio;
  fila.querySelector(".quitar").addEventListener("click", () => {
    if ($("filas-igv").children.length > 1) fila.remove();
  });
  $("filas-igv").appendChild(fila);
}

const numeroONulo = (valor) => (valor === "" ? null : Number(valor));

async function calcularIgv(evento) {
  evento.preventDefault();
  ocultar("error-igv");
  const productos = [...$("filas-igv").children].map((fila) => ({
    nombreProducto: fila.querySelector(".p-nombre").value,
    cantidad: numeroONulo(fila.querySelector(".p-cantidad").value),
    precio: numeroONulo(fila.querySelector(".p-precio").value)
  }));
  try {
    mostrarMontos("resultado-igv", await llamarApi("/igv", { method: "POST", body: JSON.stringify({ productos }) }));
  } catch (error) {
    ocultar("resultado-igv");
    mostrarError("error-igv", error);
  }
}

/* ---------- Ventas ---------- */
async function registrarVenta(evento) {
  evento.preventDefault();
  ocultar("error-venta");
  const venta = {
    nombreCliente: $("v-cliente").value,
    rucCliente: $("v-ruc").value,
    nombreProducto: $("v-producto").value,
    cantidad: numeroONulo($("v-cantidad").value),
    precio: numeroONulo($("v-precio").value)
  };
  try {
    const guardada = await llamarApi("/ventas", { method: "POST", body: JSON.stringify(venta) });
    mostrarMontos("resultado-venta", guardada);
    aviso(`${t("ventaOk")} ${guardada.id}`);
    evento.target.reset();
  } catch (error) {
    ocultar("resultado-venta");
    mostrarError("error-venta", error);
  }
}

async function cargarVentas() {
  ocultar("error-ventas");
  const cuerpo = $("filas-ventas");
  try {
    const ventas = await llamarApi("/ventas");
    cuerpo.replaceChildren();
    if (!ventas.length) {
      const fila = cuerpo.insertRow();
      const celda = fila.insertCell();
      celda.colSpan = 8;
      celda.textContent = t("sinVentas");
      return;
    }
    ventas.forEach((v) => {
      const fila = cuerpo.insertRow();
      [v.id, v.nombreCliente, v.rucCliente, v.nombreProducto, v.cantidad].forEach((valor) => {
        fila.insertCell().textContent = valor;
      });
      [v.subtotal, v.igv, v.total].forEach((valor) => {
        const celda = fila.insertCell();
        celda.className = "num";
        celda.textContent = dinero(valor);
      });
    });
  } catch (error) {
    mostrarError("error-ventas", error);
  }
}

/* ---------- Usuarios ---------- */
async function cargarUsuarios() {
  try {
    const usuarios = await llamarApi("/users");
    $("lista-usuarios").replaceChildren(
      ...usuarios.map((u) => {
        const item = document.createElement("li");
        const nombre = document.createElement("strong");
        nombre.textContent = `${u.nombre} ${u.apellido}`;
        const edad = document.createElement("span");
        edad.textContent = `${u.edad} ${t("anios")}`;
        item.append(nombre, edad);
        return item;
      })
    );
  } catch (error) {
    mostrarError("error-usuario", error);
  }
}

async function registrarUsuario(evento) {
  evento.preventDefault();
  ocultar("error-usuario");
  const persona = {
    nombre: $("u-nombre").value,
    apellido: $("u-apellido").value,
    edad: numeroONulo($("u-edad").value)
  };
  try {
    await llamarApi("/users", { method: "POST", body: JSON.stringify(persona) });
    aviso(t("usuarioOk"));
    evento.target.reset();
    cargarUsuarios();
  } catch (error) {
    mostrarError("error-usuario", error);
  }
}

/* ---------- Pestañas ---------- */
function cambiarPestana(nombre) {
  document.querySelectorAll(".tab").forEach((b) => b.classList.toggle("active", b.dataset.tab === nombre));
  document.querySelectorAll(".panel").forEach((p) => p.classList.toggle("hidden", p.id !== `panel-${nombre}`));
  if (nombre === "ventas") cargarVentas();
  if (nombre === "usuarios") cargarUsuarios();
}

/* ---------- Inicio ---------- */
document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll(".tab").forEach((b) => b.addEventListener("click", () => cambiarPestana(b.dataset.tab)));
  $("idioma").addEventListener("change", (e) => {
    idioma = e.target.value;
    try { localStorage.setItem("idioma", idioma); } catch { /* sin almacenamiento */ }
    aplicarIdioma();
  });
  $("agregar-fila").addEventListener("click", () => agregarFila());
  $("form-igv").addEventListener("submit", calcularIgv);
  $("form-venta").addEventListener("submit", registrarVenta);
  $("form-usuario").addEventListener("submit", registrarUsuario);
  $("recargar-ventas").addEventListener("click", cargarVentas);

  agregarFila("Teclado", 2, "50.00");
  agregarFila("Mouse", 3, "30.00");
  aplicarIdioma();
});
