package es.ies.cm.dam2.pmdm.eventogo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

public class NotificacionesHelper {
    private final static String CANAL_ID = "canal_eventogo"; //id de las notificaciones

    public static void crearCanal(Context context){
        //creamos el canal de notificaicones
        NotificationChannel canal = new NotificationChannel(CANAL_ID, context.getString(R.string.canal_nombre), NotificationManager.IMPORTANCE_DEFAULT);
        // pedimos al sistema el gestor de notificaciones
        NotificationManager gestor = context.getSystemService(NotificationManager.class);
        // y le entregamos el canal para que Android lo registre
        gestor.createNotificationChannel(canal);
    }
}