package es.ies.cm.dam2.pmdm.eventogo.web;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

// Un evento como lo devuelve TicketFairy con solo los campos que usamos.
// Implementa Serializable para poder mandarlo en un Intent a la pantalla de detalle, igual que el Evento
public class EventoWeb implements Serializable {

    // Nombre del extra con el que viaja en los Intent
    public static final String EXTRA = "eventoWeb";

    @SerializedName("displayName")
    private String nombre;

    @SerializedName("shortDescription")
    private String descripcion;

    // Fecha en formato ISO con zona horaria
    @SerializedName("startDate")
    private String fechaInicio;

    @SerializedName("endDate")
    private String fechaFin;

    @SerializedName("imageURL")
    private String imagen;

    @SerializedName("thumbnailURL")
    private String miniatura;

    @SerializedName("url")
    private String enlace;

    @SerializedName("startingPrice")
    private Precio precio;

    @SerializedName("venue")
    private Lugar lugar;

    @SerializedName("brand")
    private Organizador organizador;

    // Objetos anidados del JSON. Serializable también, porque van dentro del EventoWeb
    public static class Precio implements Serializable {
        @SerializedName("amount")
        private String cantidad;   // llega como texto, por ejemplo "350.00"
        @SerializedName("currency")
        private String moneda;     // por ejemplo "MXN"
    }

    public static class Lugar implements Serializable {
        @SerializedName("name")
        private String nombre;
        @SerializedName("city")
        private String ciudad;
        @SerializedName("country")
        private String pais;
    }

    public static class Organizador implements Serializable {
        @SerializedName("name")
        private String nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public String getImagen() {
        return imagen;
    }

    // Para la lista usamos la miniatura (pesa menos); si no hay, la imagen grande
    public String getMiniatura() {
        return (miniatura != null && !miniatura.isEmpty()) ? miniatura : imagen;
    }

    public String getEnlace() {
        return enlace;
    }

    // Año del evento, son los 4 primeros caracteres de la fecha
    public String getAnio() {
        return tieneFecha(fechaInicio) ? fechaInicio.substring(0, 4) : "";
    }

    // Fecha en el formato de la app (dd/MM/yyyy)
    public String getFechaApp() {
        if (!tieneFecha(fechaInicio)) return "";
        return fechaInicio.substring(8, 10) + "/" + fechaInicio.substring(5, 7) + "/" + fechaInicio.substring(0, 4);
    }

    // Hora de inicio. Si falta, 00:00
    public String getHoraInicio() {
        return horaDe(fechaInicio, "00:00");
    }

    // Hora de fin. Si la API no la manda, usamos la de inicio
    public String getHoraFin() {
        return horaDe(fechaFin, getHoraInicio());
    }

    // Nombre del recinto, puede ser null
    public String getNombreLugar() {
        return (lugar != null && lugar.nombre != null) ? lugar.nombre : "";
    }

    // Enseñar el recinto y la ciudad en pantalla, salvo que venga vacío
    public String getLugarCompleto() {
        if (lugar == null) return "";
        StringBuilder sb = new StringBuilder();
        if (lugar.nombre != null && !lugar.nombre.isEmpty()) sb.append(lugar.nombre);
        if (lugar.ciudad != null && !lugar.ciudad.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(lugar.ciudad);
        }
        return sb.toString();
    }

    public String getPais() {
        return (lugar != null && lugar.pais != null) ? lugar.pais : "";
    }

    public String getOrganizador() {
        return (organizador != null && organizador.nombre != null) ? organizador.nombre : "";
    }

    // Precio listo para mostrar, está en pesos mxn . Vacío si el evento no tiene precio
    public String getPrecioTexto() {
        if (precio == null || precio.cantidad == null) return "";
        return precio.cantidad + (precio.moneda != null ? " " + precio.moneda : "");
    }

    // La fecha ISO mínima que necesitamos tiene que medir al menos 16 caracteres
    private boolean tieneFecha(String f) {
        return f != null && f.length() >= 16;
    }

    private String horaDe(String f, String porDefecto) {
        return tieneFecha(f) ? f.substring(11, 16) : porDefecto;
    }
}
