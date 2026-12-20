package es.ies.cm.dam2.pmdm.eventogo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import es.ies.cm.dam2.pmdm.eventogo.web.EventoWeb;

// Detalle de un evento encontrado en la web, con el botón de guardarlo en la colección (Room)
public class FichaEventoWeb extends AppCompatActivity {

    // el nombre con el que se ha guardado, para que BuscarEvento lo busque en local
    public static final String EXTRA_NOMBRE_GUARDADO = "nombreGuardado";

    // Asistentes por defecto, ya que la web de la API no los da, y la app pide un mínimo de 5
    private static final int ASISTENTES_POR_DEFECTO = 50;

    private EventoWeb eventoWeb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ficha_evento_web);

        eventoWeb = (EventoWeb) getIntent().getSerializableExtra(EventoWeb.EXTRA);

        ImageView imgFicha = findViewById(R.id.imgFichaWeb);
        TextView tvNombre = findViewById(R.id.tvNombreWeb);
        TextView tvAnio = findViewById(R.id.tvAnioWeb);
        TextView tvFecha = findViewById(R.id.tvFechaWeb);
        TextView tvLugar = findViewById(R.id.tvLugarWeb);
        TextView tvPais = findViewById(R.id.tvPaisWeb);
        TextView tvPrecio = findViewById(R.id.tvPrecioWeb);
        TextView tvOrganizador = findViewById(R.id.tvOrganizadorWeb);
        TextView tvDescripcion = findViewById(R.id.tvDescripcionWeb);
        Button btnAtras = findViewById(R.id.btnAtrasWeb);
        Button btnGuardar = findViewById(R.id.btnGuardarWeb);

        // Glide carga la imagen grande desde su URL
        Glide.with(this)
                .load(eventoWeb.getImagen())
                .placeholder(R.drawable.otro)
                .error(R.drawable.otro)
                .into(imgFicha);

        // Nombre, año y fecha/horario salen siempre
        tvNombre.setText(eventoWeb.getNombre());
        tvAnio.setText(getString(R.string.web_ficha_anio, eventoWeb.getAnio()));
        tvFecha.setText(getString(R.string.web_ficha_fecha, eventoWeb.getFechaApp(),
                eventoWeb.getHoraInicio(), eventoWeb.getHoraFin()));
        // El resto de datos son opcionales, si la API no los manda, ese TextView se esconde
        mostrarSiHay(tvLugar, eventoWeb.getLugarCompleto(), R.string.web_ficha_lugar);
        mostrarSiHay(tvPais, eventoWeb.getPais(), R.string.web_ficha_pais);
        mostrarSiHay(tvPrecio, eventoWeb.getPrecioTexto(), R.string.web_ficha_precio);
        mostrarSiHay(tvOrganizador, eventoWeb.getOrganizador(), R.string.web_ficha_organizador);
        String descripcion = eventoWeb.getDescripcion();
        if (descripcion == null || descripcion.trim().isEmpty()) {
            tvDescripcion.setVisibility(View.GONE);
        } else {
            tvDescripcion.setText(descripcion);
        }

        btnAtras.setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> guardar(btnGuardar));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fichaEventoWeb), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Pone el texto formateado con el string indicado, o esconde el TextView si el dato está vacío
    private void mostrarSiHay(TextView tv, String dato, int idString) {
        if (dato == null || dato.isEmpty()) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setText(getString(idString, dato));
        }
    }

    // Convierte el evento de la web en un Evento de la app y lo guarda en Room como evento del catálogo
    private void guardar(Button btnGuardar) {
        btnGuardar.setEnabled(false); // para que no lo guarden dos veces seguidas

        // Lo que la web no da lo rellenamos con valores válidos para la app
        String cliente = eventoWeb.getOrganizador().isEmpty() ? getString(R.string.web_cliente_defecto) : eventoWeb.getOrganizador();
        String fecha = eventoWeb.getFechaApp().isEmpty()
                ? new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())
                : eventoWeb.getFechaApp();
        String lugar = eventoWeb.getLugarCompleto().isEmpty() ? getString(R.string.web_cliente_defecto) : eventoWeb.getLugarCompleto();

        // tipo "Otro", 1 servicio y sin AV
        Evento evento = new Evento(eventoWeb.getNombre(), "Otro", cliente, ASISTENTES_POR_DEFECTO, fecha,
                eventoWeb.getHoraInicio(), eventoWeb.getHoraFin(), 1, false, lugar);
        evento.setUsuarioId(Evento.SIN_DUENO);

        // Room va en el hilo aparte
        AppDatabase.ejecutor.execute(() -> {
            EventoDao dao = AppDatabase.getInstance(this).eventoDao();
            // si ya hay uno con ese mismo nombre en el catálogo no lo duplicamos
            List<Evento> yaGuardados = dao.buscarCatalogo(evento.getNombre(), 0);
            boolean yaEstaba = !yaGuardados.isEmpty();
            if (!yaEstaba) {
                dao.insertar(evento);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, yaEstaba ? R.string.web_ya_guardado : R.string.web_guardado,
                        Toast.LENGTH_SHORT).show();
                // devolvemos el nombre a BuscarEvento para que busque en local y lo encuentre
                Intent resultado = new Intent();
                resultado.putExtra(EXTRA_NOMBRE_GUARDADO, evento.getNombre());
                setResult(RESULT_OK, resultado);
                finish();
            });
        });
    }
}
