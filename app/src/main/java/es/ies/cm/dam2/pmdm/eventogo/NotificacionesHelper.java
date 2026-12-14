package es.ies.cm.dam2.pmdm.eventogo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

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

    public static void notificacionSinPortada(Context context, Evento evento){
        //Creamos la notificacion indicando a que canal pertenece y utilizando los strings creados
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.mipmap.ic_launcher) //icono pequeño de la app
                .setContentTitle(context.getString(R.string.noti_titulo_sin_portada))
                //para rellenar el %1$s le pedimos el nombre del evento y lo pasamos al string
                .setContentText(context.getString(R.string.noti_texto_sin_portada, evento.getNombre()))
                .setAutoCancel(true);
        //Intent a la ficha del evento con lo que se le manda desde Coleccion
        Intent i = new Intent(context, FichaEvento.class);
        i.putExtra(Evento.EXTRA, evento.getClass());//obtiene el evento entero
        i.putExtra(Login.EXTRA_USUARIO_ID, evento.getUsuarioId()); //para que se guarde el fav en el wishlist del usuario
        //Utilizamos un pending intent para que se lance al pulsar en la notificacion
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                evento.getId(),
                i,
                //si los flags se cae la app porque desde la version android 12 es obligatorio
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);
        //Enviamos la notificacion con un id, utilizando el gestor
        NotificationManager gestor = context.getSystemService(NotificationManager.class);
        gestor.notify(evento.getId(), builder.build()); //segun el id del evento que le llega, construye la notificacion
    }

}