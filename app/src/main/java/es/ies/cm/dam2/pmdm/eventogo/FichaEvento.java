package es.ies.cm.dam2.pmdm.eventogo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;


// FICHA del evento
// recibe el Evento entero (Serializable) en vez de campos sueltos.
// La abren NuevoEvento y Coleccion.
public class FichaEvento extends AppCompatActivity implements FichaFragment.CallbackFicha {
    TextView tvFavorito;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ficha_evento);

        // Recogemos el Evento que nos mandan en el Intent
        Evento evento = (Evento) getIntent().getSerializableExtra(Evento.EXTRA);
        // Solo cargamos el fragment la primera vez que se abre la pantalla.
        // Si se gira el móvil, Android ya lo recupera solo y, si lo cargáramos otra vez, se duplicaría
        if (savedInstanceState == null) {
            //Pedir el Fragment e instanciarlo
            FragmentManager fragmentManager = getSupportFragmentManager();
            //crear la transaccion
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            //crear una instancia del fragmento a cargar (findFragmentById solo recupera uno que ya está puesto)
            FichaFragment fragment = FichaFragment.newInstance(evento);
            //Añadir el fragmento a la transacción indicando donde lo vamos a cargar: el contenedor del layout
            fragmentTransaction.replace(R.id.contenedorFicha, fragment);
            //Ejecutar trans
            fragmentTransaction.commit();
        }



        // ATRAS
        Button btnAtras = findViewById(R.id.btnAtras);
        btnAtras.setOnClickListener(v -> finish());

        // SIGUIENTE lleva a la reunión
        Button btnSiguiente = findViewById(R.id.btnSig);
        btnSiguiente.setOnClickListener(v -> {
            Intent i = new Intent(this, Reunion.class);
            // la reunión se guarda en Room ligada a este evento, así que le mandamos su id
            i.putExtra(Reunion.EXTRA_EVENTO_ID, evento.getId());
            startActivity(i);
        });

        //DATOS
        Button btnDatos = findViewById(R.id.btnDatos);
        btnDatos.setOnClickListener(v ->{
            //Pedir el Fragment e instanciarlo
            FragmentManager fragmentManager = getSupportFragmentManager();
            //crear la transaccion
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            //crear una instancia del fragmento a cargar (findFragmentById solo recupera uno que ya está puesto)
            FichaFragment fragment = FichaFragment.newInstance(evento);
            //Añadir el fragmento a la transacción indicando donde lo vamos a cargar: el contenedor del layout
            fragmentTransaction.replace(R.id.contenedorFicha, fragment);
            //Ejecutar trans
            fragmentTransaction.commit();
        });

        //FOTO
        Button btnFoto = findViewById(R.id.btnFoto);
        btnFoto.setOnClickListener(v ->{
            //Pedir el Fragment e instanciarlo
            FragmentManager fragmentManager = getSupportFragmentManager();
            //crear la transaccion
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            //crear una instancia del fragmento a cargar (findFragmentById solo recupera uno que ya está puesto)
            PortadaFragment fragmentP = PortadaFragment.newInstance(evento);
            //Añadir el fragmento a la transacción indicando donde lo vamos a cargar: el contenedor del layout
            fragmentTransaction.replace(R.id.contenedorFicha, fragmentP);
            //Ejecutar trans
            fragmentTransaction.commit();
        });

        // VER REUNIONES lista las reuniones de este evento
        Button btnVerReuniones = findViewById(R.id.btnVerReuniones);
        btnVerReuniones.setOnClickListener(v -> {
            Intent i = new Intent(this, ListaReuniones.class);
            i.putExtra(Reunion.EXTRA_EVENTO_ID, evento.getId());
            startActivity(i);
        });

        //Text view de favoritos que usamos abajo en el metodo de la interfaz
        tvFavorito = findViewById(R.id.tvFavorito);
        // -1 si no hay usuario logueado, igual que en el fragment
        int usuarioId = getIntent().getIntExtra(Login.EXTRA_USUARIO_ID, -1);
        if (usuarioId == -1) {
            // sin usuario no hay lista personal, así que escondemos el texto de favorito
            tvFavorito.setVisibility(View.GONE);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fichaEvento), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onFavoritoCambiado(boolean favorito) {
        //y aqui obtenemos el resultado de lo que se ha hecho con el callback en fichafragment
       tvFavorito.setText(getString(R.string.ficha_favorito, getString(favorito ? R.string.respuesta_si : R.string.respuesta_no)));
    }
}
