package es.ies.cm.dam2.pmdm.eventogo;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FichaFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FichaFragment extends Fragment {

    //interfaz para avisar a la Activity de que el favorito ha cambiado
    public interface CallbackFicha {
        //true = favorito, false = no favorito.
        void onFavoritoCambiado(boolean favorito);
    }

    private final static String ARG_EVENTO = "evento";
    private Evento evento;
    private CallbackFicha callback;
    public FichaFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment FichaFragment.
     */
    public static FichaFragment newInstance(Evento evento) {
        FichaFragment fragment = new FichaFragment();
        Bundle args = new Bundle();
        //evento es serializable
        args.putSerializable(ARG_EVENTO, evento);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //si ha recibido argumentos
        if (getArguments() != null) {
            evento = (Evento) getArguments().getSerializable(ARG_EVENTO);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        //cargar el layout del fragmento
       View view = inflater.inflate(R.layout.fragment_ficha, container,false);

        // En un fragment los findViewById se hacen sobre la vista del fragment
        TextView tvNombre = view.findViewById(R.id.tvNombre);
        TextView tvTipo = view.findViewById(R.id.tvTipo);
        TextView tvCliente = view.findViewById(R.id.tvCliente);
        TextView tvAsistentes = view.findViewById(R.id.tvAsistentes);
        TextView tvFecha = view.findViewById(R.id.tvFecha);
        TextView tvServicios = view.findViewById(R.id.tvServ);
        TextView tvAV = view.findViewById(R.id.tvAvs);
        TextView tvHorario = view.findViewById(R.id.tvHorario);
        TextView tvLugar = view.findViewById(R.id.tvLugar);
        TextView tvDuracion = view.findViewById(R.id.tvDuracion);
        RatingBar rbValoracion = view.findViewById(R.id.rbValoracion);

        // Cada texto sale de strings con su dato numérico dentro.
        // ANtes usábamos "this" como contexto, ahora va requireContext por fragment
        tvNombre.setText(getString(R.string.ficha_nombre, evento.getNombre()));
        tvFecha.setText(getString(R.string.ficha_fecha, evento.getFecha()));
        tvTipo.setText(getString(R.string.ficha_tipo, Textos.tipo(requireContext(), evento.getTipo())));
        tvCliente.setText(getString(R.string.ficha_cliente, evento.getCliente()));
        tvAsistentes.setText(getString(R.string.ficha_asistentes, evento.getAsistentes()));
        tvServicios.setText(getString(R.string.ficha_servicios, evento.getServicios()));
        tvDuracion.setText(getString(R.string.ficha_duracion, evento.getDuracion()));
        tvAV.setText(getString(R.string.ficha_av,
                getString(evento.isIncluyeAV() ? R.string.respuesta_si : R.string.respuesta_no)));
        tvHorario.setText(getString(R.string.ficha_horario, evento.getHoraInicio(), evento.getHoraFin()));
        tvLugar.setText(getString(R.string.ficha_lugar, Textos.lugar(requireContext(), evento.getLugar())));

        // Mostrar las estrellas de complejidad (según los servicios).
        rbValoracion.setRating(evento.getComplejidad());
        rbValoracion.setIsIndicator(true);

        // cada línea del presu estimado sale de la clase Presupuesto.
        // Solo se enseña en los eventos de una cuenta, no en los ejemplos del catálogo (que no tienen dueño)
        TextView tvPresupuesto = view.findViewById(R.id.tvPresupuesto);
        if (evento.getUsuarioId() == Evento.SIN_DUENO) {
            tvPresupuesto.setVisibility(View.GONE);
        } else {
            String presupuesto = getString(R.string.presupuesto_titulo) + "\n";
            if (evento.isIncluyeAV()) {
                // con AV: personal + horas extra (si las hay) + montaje + AV
                presupuesto += getString(R.string.presupuesto_personal, Presupuesto.tecnicos(evento),
                        Presupuesto.euros(Presupuesto.jornadas(evento))) + "\n";
                if (Presupuesto.horasExtra(evento) > 0) {
                    presupuesto += getString(R.string.presupuesto_extra, Presupuesto.horasExtra(evento),
                            Presupuesto.euros(Presupuesto.extras(evento))) + "\n";
                }
                presupuesto += getString(R.string.presupuesto_montaje, Presupuesto.euros(Presupuesto.MONTAJE_DESMONTAJE)) + "\n"
                        + getString(R.string.presupuesto_av, Presupuesto.euros(Presupuesto.av(evento))) + "\n";
            } else {
                // sin AV: el cliente solo quiere personal y es una tarifa fija
                presupuesto += getString(R.string.presupuesto_solo_personal,
                        Presupuesto.euros(Presupuesto.TARIFA_SOLO_PERSONAL)) + "\n";
            }
            presupuesto += getString(R.string.presupuesto_total, Presupuesto.euros(Presupuesto.total(evento))) + "\n"
                    + getString(R.string.presupuesto_aviso);
            tvPresupuesto.setText(presupuesto);
        }

        // SWITCH DE FAVORITO, si esta marcado, el evento está en la lista personal del usuario.
        // -1 no hay usuario ni lista personal y escondemos el Switch y el texto de favorito de la Activity
        int usuarioId = requireActivity().getIntent().getIntExtra(Login.EXTRA_USUARIO_ID, -1);
        MaterialSwitch swFavorito = view.findViewById(R.id.swFavorito);
        if (usuarioId == -1) {
            // sin usuario no hay lista personal: escondemos el switch (el texto de la Activity lo esconde ella)
            swFavorito.setVisibility(View.GONE);
        } else {
            EventosDB bd = new EventosDB(requireContext());
            // Guardamos la Activity en una variable, de tal amnera que, si el hilo termina
            // cuando el fragment ya no está el requireActivity daría error
            FragmentActivity activity = requireActivity();
            // Primero miramos en el hilo aparte si ya es favorito, y se pone el estado en el principal
            AppDatabase.ejecutor.execute(() -> {
                boolean esFavorito = bd.obtenerIdsWishlist(usuarioId).contains(evento.getId());
                activity.runOnUiThread(() -> {
                    swFavorito.setChecked(esFavorito);
                    if (callback != null) {
                        //la activity pinta el texto correcto según lo marcado
                        callback.onFavoritoCambiado(esFavorito);
                    }
                    // El listener se pone después del estado inicial, si no se ejecutaría solo al marcarlo
                    swFavorito.setOnCheckedChangeListener((boton, marcado) -> {
                        // El aviso a la Activity va aquí, en el hilo principal
                        if (callback != null) {
                            callback.onFavoritoCambiado(marcado);
                        }
                        /*
                        si se marca como favorito, que se llame al metodo dentro de notificacioneshelper
                        que se ha creado para cuando se enciende el switch de favorito
                         */
                        if(marcado){
                            NotificacionesHelper.notificarFavorito(requireContext(), evento);
                        }
                        // Y guardamos el cambio en la BD en el hilo aparte
                        AppDatabase.ejecutor.execute(() -> {
                            if (marcado) {
                                bd.anadirAWishlist(usuarioId, evento.getId()); // añade a la lista
                            } else {
                                bd.quitarDeWishlist(usuarioId, evento.getId()); // quita de la lista
                            }
                        });
                    });
                });
            });
        }

        return view;
    }
    /*
    FichaFragment necesita un teléfono para llamar a la Activity y avisarle del favorito.
    El teléfono es un campo de tipo CallbackFicha. Pero el fragment no sabe quién es su Activity hasta que se pega a ella,
    y eso pasa en onAttach. Allí le damos el teléfono. Cuando se despega (onDetach), lo soltamos para no dejar una referencia colgando.
     */
//context es la Activity a la que se pega el fragment
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if(context instanceof CallbackFicha){
            callback = (CallbackFicha) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        callback = null;
    }
}