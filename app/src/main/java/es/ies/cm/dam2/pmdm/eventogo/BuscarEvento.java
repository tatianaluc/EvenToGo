package es.ies.cm.dam2.pmdm.eventogo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import es.ies.cm.dam2.pmdm.eventogo.web.EventoWeb;
import es.ies.cm.dam2.pmdm.eventogo.web.RespuestaEventos;
import es.ies.cm.dam2.pmdm.eventogo.web.TicketFairyClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscarEvento extends AppCompatActivity {

    // lista con los resultados,como  el adapter la tiene guardada, usamos esta misma opción
    private final ArrayList<Evento> resultados = new ArrayList<>();
    private ArrayAdapter<Evento> adapterResultados;

    private EditText etNombre;
    private EditText etMinAsistentes;
    private RadioGroup rgModo;
    private ListView lvResultados;

    // --- búsqueda en la web (practica 17) ---
    private final ArrayList<EventoWeb> resultadosWeb = new ArrayList<>();
    private EventosWebAdapter adapterWeb;
    private LinearLayout panelWeb;
    private TextView tvNoColeccion, tvEstadoWeb, tvAtribucion;
    private Button btnWeb, btnReintentar;
    private ProgressBar progressWeb;
    private RecyclerView rvWeb;
    // el texto que se buscó en local (y que se manda a la web), para que el reintentar use el mismo
    private String textoBuscado = "";
    // Lanza la ficha del evento web y nos avisa cuando se vuelve de ella (si se guardó, RESULT_OK)
    private ActivityResultLauncher<Intent> lanzadorFichaWeb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_buscar_evento);

        etNombre = findViewById(R.id.etNombreEvBuscar);
        etMinAsistentes = findViewById(R.id.etMinAsistentes);
        rgModo = findViewById(R.id.rgModo);
        Button btnBuscar = findViewById(R.id.btnBuscar);
        Button btnAtras = findViewById(R.id.btnAtras);
        lvResultados = findViewById(R.id.lvResultados);

        panelWeb = findViewById(R.id.panelWeb);
        tvNoColeccion = findViewById(R.id.tvNoColeccion);
        tvEstadoWeb = findViewById(R.id.tvEstadoWeb);
        tvAtribucion = findViewById(R.id.tvAtribucion);
        btnWeb = findViewById(R.id.btnWeb);
        btnReintentar = findViewById(R.id.btnReintentar);
        progressWeb = findViewById(R.id.progressWeb);
        rvWeb = findViewById(R.id.rvWeb);

        // RecyclerView de la web: al pulsar un evento abrimos su ficha (lambda del OnEventoClick)
        adapterWeb = new EventosWebAdapter(resultadosWeb, evento -> {
            Intent intent = new Intent(this, FichaEventoWeb.class);
            intent.putExtra(EventoWeb.EXTRA, evento);
            lanzadorFichaWeb.launch(intent);
        });
        rvWeb.setLayoutManager(new LinearLayoutManager(this));
        rvWeb.setAdapter(adapterWeb);

        // Cuando FichaEventoWeb se cierra: si se ha guardado el evento, escribimos su nombre en el buscador y
        // volvemos a buscar en local, que ahora SÍ lo encuentra y ya no ofrece la web
        lanzadorFichaWeb = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
            if (resultado.getResultCode() == RESULT_OK && resultado.getData() != null) {
                etNombre.setText(resultado.getData().getStringExtra(FichaEventoWeb.EXTRA_NOMBRE_GUARDADO));
                etMinAsistentes.setText(""); // el evento guardado tiene asistentes por defecto, que no se cuelen en el filtro
                rgModo.check(R.id.rbContiene);
                buscar();
            }
        });

        btnWeb.setOnClickListener(v -> buscarEnWeb());
        btnReintentar.setOnClickListener(v -> buscarEnWeb());

        // El adapter enseña cada Evento gracias al to string, que ya tiene nombre, cliente, fecha, horario y lugar
        adapterResultados = new ArrayAdapter<Evento>(this, android.R.layout.simple_list_item_1, resultados) {
            @NonNull
            @Override
            public View getView(int posicion, View convertView, @NonNull ViewGroup parent) {
                TextView fila = (TextView) super.getView(posicion, convertView, parent);
                Evento e = getItem(posicion);
                // el texto sale de strings
                fila.setText(BuscarEvento.this.getString(R.string.evento_resumen, e.getNombre(),
                        Textos.tipo(BuscarEvento.this, e.getTipo()), e.getCliente(), e.getAsistentes(),
                        e.getFecha(), e.getHoraInicio(), e.getHoraFin(), e.getServicios(), e.getDuracion(),
                        Textos.lugar(BuscarEvento.this, e.getLugar())));
                return fila;
            }
        };
        lvResultados.setAdapter(adapterResultados);

        // al pulsar un resultado se abre su ficha, como en la colección
        lvResultados.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, FichaEvento.class);
            intent.putExtra(Evento.EXTRA, resultados.get(position));
            // reenviamos el usuario (si lo hay) a la ficha para el Switch de favorito
            intent.putExtra(Login.EXTRA_USUARIO_ID, getIntent().getIntExtra(Login.EXTRA_USUARIO_ID, -1));
            startActivity(intent);
        });

        btnBuscar.setOnClickListener(v -> buscar());
        btnAtras.setOnClickListener(v -> finish());

        // al abrir la pantalla, sin filtros, se muestran todos los eventos
        buscar();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.buscarEvento), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Lee los filtros, pregunta a Room y enseña lo que devuelve
    private void buscar() {
        String nombre = etNombre.getText().toString().trim();
        // qué radiobutton está marcado en el grupo, si Empieza por o Contiene
        boolean empiezaPor = rgModo.getCheckedRadioButtonId() == R.id.rbEmpieza;
        // si deja los asistentes mínimos vacíos, se busca con 0 y entran todos
        String textoMin = etMinAsistentes.getText().toString().trim();
        int minAsistentes = textoMin.isEmpty() ? 0 : Integer.parseInt(textoMin);

        // El LIKE "Empieza por" es texto%, y "Contiene" es %texto%
        String patron = empiezaPor ? nombre + "%" : "%" + nombre + "%";

        // La consulta a Room va en el hilo aparte y los resultados se muestran en el principal
        AppDatabase.ejecutor.execute(() -> {
            List<Evento> encontrados = AppDatabase.getInstance(this).eventoDao()
                    .buscarCatalogo(patron, minAsistentes); // solo busca en el catálogo
            runOnUiThread(() -> {
                resultados.clear();
                resultados.addAll(encontrados);
                adapterResultados.notifyDataSetChanged();
                Toast.makeText(this, getString(R.string.eventos_encontrados, resultados.size()),
                        Toast.LENGTH_SHORT).show();

                // Búsqueda en local primero: si hay resultados se enseña la lista y NO se ofrece la web.
                // Si no hay ninguno (y se ha escrito algo), se enseña "No está en tu colección" y el botón de la web
                textoBuscado = nombre;
                if (resultados.isEmpty() && !nombre.isEmpty()) {
                    mostrarOfertaWeb();
                } else {
                    lvResultados.setVisibility(View.VISIBLE);
                    panelWeb.setVisibility(View.GONE);
                }
            });
        });
    }

    // Esconde la lista local y enseña solo el aviso y el botón de buscar en la web
    private void mostrarOfertaWeb() {
        lvResultados.setVisibility(View.GONE);
        panelWeb.setVisibility(View.VISIBLE);
        tvNoColeccion.setVisibility(View.VISIBLE);
        btnWeb.setVisibility(View.VISIBLE);
        btnWeb.setEnabled(true);
        progressWeb.setVisibility(View.GONE);
        tvEstadoWeb.setVisibility(View.GONE);
        btnReintentar.setVisibility(View.GONE);
        rvWeb.setVisibility(View.GONE);
        tvAtribucion.setVisibility(View.GONE);
    }

    // Busca en la API de TicketFairy el mismo texto que se buscó en local.
    // enqueue ya hace la llamada en un hilo aparte y devuelve la respuesta en el principal, así que no hace falta el ejecutor
    private void buscarEnWeb() {
        // Estado "cargando": solo se ve la rueda
        btnWeb.setEnabled(false);
        progressWeb.setVisibility(View.VISIBLE);
        tvEstadoWeb.setVisibility(View.GONE);
        btnReintentar.setVisibility(View.GONE);
        rvWeb.setVisibility(View.GONE);
        tvAtribucion.setVisibility(View.GONE);

        TicketFairyClient.getServicio()
                .buscarEventos(textoBuscado, "upcoming", "start_date", "asc", 30)
                .enqueue(new Callback<RespuestaEventos>() {
                    @Override
                    public void onResponse(@NonNull Call<RespuestaEventos> call, @NonNull Response<RespuestaEventos> respuesta) {
                        progressWeb.setVisibility(View.GONE);
                        // código HTTP que no es 2xx o cuerpo vacío = error del servidor
                        if (!respuesta.isSuccessful() || respuesta.body() == null) {
                            mostrarErrorWeb();
                            return;
                        }
                        List<EventoWeb> encontrados = respuesta.body().getEventos();
                        resultadosWeb.clear();
                        resultadosWeb.addAll(encontrados);
                        adapterWeb.notifyDataSetChanged();
                        if (encontrados.isEmpty()) {
                            // sin resultados
                            btnWeb.setEnabled(true);
                            tvEstadoWeb.setText(R.string.web_sin_resultados);
                            tvEstadoWeb.setVisibility(View.VISIBLE);
                        } else {
                            // resultados: lista + "Datos: TicketFairy"
                            rvWeb.setVisibility(View.VISIBLE);
                            tvAtribucion.setVisibility(View.VISIBLE);
                        }
                    }

                    // se llama si no hay internet, se corta la conexión, etc.
                    @Override
                    public void onFailure(@NonNull Call<RespuestaEventos> call, @NonNull Throwable t) {
                        progressWeb.setVisibility(View.GONE);
                        mostrarErrorWeb();
                    }
                });
    }

    // Estado de error: mensaje + botón de reintentar
    private void mostrarErrorWeb() {
        tvEstadoWeb.setText(R.string.web_error);
        tvEstadoWeb.setVisibility(View.VISIBLE);
        btnReintentar.setVisibility(View.VISIBLE);
    }
}