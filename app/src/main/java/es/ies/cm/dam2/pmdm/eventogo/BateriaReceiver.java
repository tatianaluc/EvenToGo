package es.ies.cm.dam2.pmdm.eventogo;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.BatteryManager;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class BateriaReceiver extends BroadcastReceiver {
    // nombre del fichero de preferencias y de cada dato que guardamos en él
    public static final String PREFS = "ajustes_aviso";
    public static final String CLAVE_TELEFONO = "telefono_aviso";
    public static final String CLAVE_ACTIVO = "aviso_activo";

    @Override
    public void onReceive(Context context, Intent intent) {
        // para comprobar en Logcat que el receptor se ejecuta
        Log.d("Bateria", "onReceive: " + intent.getAction());
        //un if que revise si ha llegado un bateria baja
        if(Intent.ACTION_BATTERY_LOW.equals(intent.getAction())){
            //el manager del sistema del sistema que sabe la info de la bateria
            BatteryManager bm = (BatteryManager) context.getSystemService(context.BATTERY_SERVICE);
            //el procentaje de bateria actual entre 0 y 100
            int nivel = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            Log.d("Bateria", "nivel: " + nivel);
            /* Con el 15, al probarlo en el emulador el aviso BATTERY_LOW llega al cruzar
            el 20%, y en el logcat sale nivel 20, así que no entra en el if y no salen los toast.
            Android solo manda este aviso una vez, al bajar del 20%, no lo repite.
            Lo he probado cambiando a <= 20 y así sí aparecen los toast y se envía el SMS.
            Lo dejo en < 15 porque es lo que pide la práctica.
             */
            if(nivel < 15){
                // aquí no hay activity, así que usamos el que llega por contexto en onReceive
                Toast.makeText(context, context.getString(R.string.nivel_bateria, nivel), Toast.LENGTH_LONG).show();
                // abrimos el fichero de preferencias de la app
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                // leemos el teléfono y el interruptor, el valor devuelve si se h guardado algo
                String telefono = prefs.getString(CLAVE_TELEFONO, "");
                boolean activo = prefs.getBoolean(CLAVE_ACTIVO, false);
                //comprobar que el aviso está activado, que hay teléfono y que tenemos permiso
                if(activo && !telefono.isEmpty()
                        && ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
                        PackageManager.PERMISSION_GRANTED){
                    Log.d("Bateria", "enviando SMS a " + telefono);
                    try {
                        // gestor de SMS del sistema
                        SmsManager smsManager = context.getSystemService(SmsManager.class);
                        // los null son avisos de enviado/entregado que no usamos
                        smsManager.sendTextMessage(telefono, null, context.getString(R.string.sms_bateria), null, null);
                        Toast.makeText(context, R.string.sms_enviado, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        // si algo falla avisamos y no se cae la app
                        Toast.makeText(context, R.string.sms_no_enviado, Toast.LENGTH_LONG).show();
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}
