package es.ies.cm.dam2.pmdm.eventogo;

import android.os.Bundle;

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

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public FichaFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FichaFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static FichaFragment newInstance(String param1, String param2) {
        FichaFragment fragment = new FichaFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        //cargar el layout del fragmento
       View view = inflater.inflate(R.layout.fragment_ficha, container,false);
       //si ha recibido argumentos
        if( getArguments() != null){
            //obtiene id
            //obtiene vista
            //carga la vista
        }
        // Recogemos el Evento que le llegó a la Activity en el Intent.

        Evento evento = (Evento) requireActivity().getIntent().getSerializableExtra(Evento.EXTRA);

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
        // Este TextView no está en el fragment, está en la Activity FichaEvento
        TextView tvFavorito = requireActivity().findViewById(R.id.tvFavorito);
        if (usuarioId == -1) {
            swFavorito.setVisibility(View.GONE);
            tvFavorito.setVisibility(View.GONE);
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
                    // El TextView de la Activity enseña si el evento es favorito
                    tvFavorito.setText(activity.getString(R.string.ficha_favorito,
                            activity.getString(esFavorito ? R.string.respuesta_si : R.string.respuesta_no)));
                    // El listener se pone después del estado inicial, si no se ejecutaría solo al marcarlo
                    swFavorito.setOnCheckedChangeListener((boton, marcado) -> {
                        // Actualizamos el TextView de la Activity al momento
                        tvFavorito.setText(activity.getString(R.string.ficha_favorito,
                                activity.getString(marcado ? R.string.respuesta_si : R.string.respuesta_no)));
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
}