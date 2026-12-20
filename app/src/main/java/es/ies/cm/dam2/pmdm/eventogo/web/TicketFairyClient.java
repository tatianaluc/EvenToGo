package es.ies.cm.dam2.pmdm.eventogo.web;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Cliente de Retrofit para la API pública de TicketFairy (no necesita clave).
// Es un singleton, igual que el OpenLibraryClient que se crea una sola vez
public class TicketFairyClient {

    // https (no http), porque Android bloquea el tráfico sin cifrar.
    private static final String URL_BASE = "https://www.ticketfairy.com/";

    private static Retrofit retrofit;

    // Devuelve el Retrofit, y si todavía no existe, lo crea. El GsonConverterFactory pasa el JSON a objetos Java
    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // Atajo para obtener directamente el servicio con los métodos de la API
    public static TicketFairyService getServicio() {
        return getClient().create(TicketFairyService.class);
    }
}
