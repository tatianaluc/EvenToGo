package es.ies.cm.dam2.pmdm.eventogo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Pantalla de la reunión: el formulario vive en ReunionFragment y esta Activity solo lo carga
// y, cuando el fragment avisa de que se ha guardado una reunión, actualiza el contador del evento
public class Reunion extends AppCompatActivity implements ReunionFragment.CallbackReunion {

    // Clave del extra con el id del evento al que pertenece la reunión
    public static final String EXTRA_EVENTO_ID = "eventoId";

    private int eventoId;
    private TextView tvContadorReuniones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reunion);

        // Id del evento al que pertenece la reunión. -1 si no llega
        eventoId = getIntent().getIntExtra(EXTRA_EVENTO_ID, -1);
        tvContadorReuniones = findViewById(R.id.tvContadorReuniones);

        // Solo cargamos el fragment la primera vez, al girar Android ya lo recupera solo
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.contenedorReunion, ReunionFragment.newInstance(eventoId))
                    .commit();
        }

        // Contador inicial con las reuniones que ya tiene el evento
        actualizarContador();

        // ATRAS
        Button btnAtras = findViewById(R.id.btnAtras);
        btnAtras.setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reunion), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // El fragment nos avisa de que se ha guardado una reunión,  volvemos a contar
    @Override
    public void onReunionGuardada() {
        actualizarContador();
    }

    // Cuenta las reuniones del evento en Room (hilo aparte) y pinta el resultado en el hilo principal
    private void actualizarContador() {
        if (eventoId == -1) {
            // sin evento no hay nada que contar
            tvContadorReuniones.setVisibility(View.GONE);
            return;
        }
        AppDatabase.ejecutor.execute(() -> {
            int total = AppDatabase.getInstance(this).reunionDao().contarDe(eventoId);
            runOnUiThread(() ->
                    tvContadorReuniones.setText(getString(R.string.reunion_contador, total)));
        });
    }
}
