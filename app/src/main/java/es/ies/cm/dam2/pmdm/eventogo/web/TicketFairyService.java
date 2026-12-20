package es.ies.cm.dam2.pmdm.eventogo.web;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Interfaz con las peticiones a la API. Retrofit crea él solo el código de cada método
public interface TicketFairyService {
    // Cada @Query se convierte en un parámetro de la URL
    @GET("api/v1/events/listing")
    Call<RespuestaEventos> buscarEventos(
            @Query("search") String texto,          // el texto que ha escrito el usuario
            @Query("section_type") String seccion,  // "upcoming" = solo eventos que todavía no han pasado
            @Query("sort") String ordenarPor,       // "start_date" = por fecha de inicio
            @Query("order") String sentido,         // "asc" = de más próximo a más lejano
            @Query("size") int tamano               // cuántos eventos queremos como máximo
    );
}
