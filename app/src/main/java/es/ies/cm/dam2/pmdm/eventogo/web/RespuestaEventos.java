package es.ies.cm.dam2.pmdm.eventogo.web;

import com.google.gson.annotations.SerializedName;

import java.util.List;

// Forma del JSON que devuelve la API, el success y la data
// Gson rellena estos atributos solo, buscando en el JSON un campo con el mismo nombre
public class RespuestaEventos {

    @SerializedName("success")
    private boolean exito;

    @SerializedName("data")
    private Datos datos;

    public boolean isExito() {
        return exito;
    }

    // Devuelve la lista de eventos
    // Si la API no manda nada, una lista vacía para no tener que comprobar null fuera
    public List<EventoWeb> getEventos() {
        if (datos == null || datos.eventos == null) {
            return new java.util.ArrayList<>();
        }
        return datos.eventos;
    }

    // Clase interna para el objeto "data"
    private static class Datos {
        @SerializedName("events")
        private List<EventoWeb> eventos;
    }
}
