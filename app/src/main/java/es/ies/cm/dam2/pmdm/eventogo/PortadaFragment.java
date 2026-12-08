package es.ies.cm.dam2.pmdm.eventogo;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PortadaFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PortadaFragment extends Fragment {

    private final static String ARG_PORTADA = "portada";
    private Evento evento;

    public PortadaFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     *
     * @return A new instance of fragment PortadaFragment.
     */
    public static PortadaFragment newInstance(Evento evento) {
        PortadaFragment fragment = new PortadaFragment();
        Bundle args = new Bundle();
        //evento es serializable
        args.putSerializable(ARG_PORTADA, evento);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            //si ha recibido argumentos
            evento = (Evento) getArguments().getSerializable(ARG_PORTADA);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        //cargar el layout del fragmento
        View view = inflater.inflate(R.layout.fragment_portada, container, false);

        // En un fragment no hay findViewById, se busca dentro de su vista
        ImageView imgPortada = view.findViewById(R.id.imgPortadaFicha);
        // Ponemos la portada del evento
        imgPortada.setImageResource(evento.getPortada());

        return view;
    }
}