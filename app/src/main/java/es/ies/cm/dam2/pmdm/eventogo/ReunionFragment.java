package es.ies.cm.dam2.pmdm.eventogo;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

// Formulario de la reunión de un evento que antes estaba dentro de la Activity Reunion.
// Recibe el id del evento por argumentos del instance y el bundle y avisa a la Activity con un callback
public class ReunionFragment extends Fragment {

    // Interfaz para avisar a la Activity de que se ha guardado una reunión
    public interface CallbackReunion {
        void onReunionGuardada();
    }

    private static final String ARG_EVENTO_ID = "eventoId";
    // Claves de lo que se guarda al girar la pantalla
    private static final String ESTADO_MENSAJE = "mensajeConfirmacion";
    private static final String ESTADO_INVITAR = "invitarVisible";

    private int eventoId = -1;
    private CallbackReunion callback;

    // campos de la clase, las usa el launcher cuando vuelve de ConfirmarReunion
    private EditText etNomCliente;
    private EditText etFechaReu;
    private RadioGroup grpLugar;
    private TextView txtConf;
    private Button btnInvitar;

    // Launcher que vuelve a esta pantalla desde ConfirmarReunion. Se declara antes de que el fragment arranque
    private ActivityResultLauncher<Intent> launcher;

    public ReunionFragment() {
        // Required empty public constructor
    }

    // Crear el fragment pasandole el id del evento en un Bundle
    public static ReunionFragment newInstance(int eventoId) {
        ReunionFragment fragment = new ReunionFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EVENTO_ID, eventoId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // si ha recibido argumentos
        if (getArguments() != null) {
            eventoId = getArguments().getInt(ARG_EVENTO_ID, -1);
        }

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // dependiendo de si escoge aceptar o cancelar, vuelve a esta pantalla
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String respuesta = result.getData()
                                .getStringExtra(ConfirmarReunion.EXTRA_ASISTENCIA);
                        String nombre = etNomCliente.getText().toString().trim();

                        // Guardamos la reunión en Room (hilo aparte), conectada al evento por su id
                        if (eventoId != -1) {
                            String fechaReunion = etFechaReu.getText().toString().trim();
                            String modalidad = grpLugar.getCheckedRadioButtonId() == R.id.online ? "Online" : "Oficina";
                            ReunionEvento reunion = new ReunionEvento(eventoId, nombre, fechaReunion, modalidad, respuesta);
                            // Guardamos la Activity para el hilo aparte, por si el fragment ya no está al terminar
                            FragmentActivity activity = requireActivity();
                            AppDatabase.ejecutor.execute(() -> {
                                AppDatabase.getInstance(activity).reunionDao().insertar(reunion);
                                // Ya guardada, avisamos a la Activity en el hilo principal para que actualice su contador
                                activity.runOnUiThread(() -> {
                                    if (callback != null) {
                                        callback.onReunionGuardada();
                                    }
                                });
                            });
                        }
                        txtConf.setText(getString(R.string.reunion_confirmada, nombre,
                                Textos.estado(requireContext(), respuesta)));
                        if ("ACEPTADO".equals(respuesta)) {
                            btnInvitar.setVisibility(View.VISIBLE);
                        } else {
                            btnInvitar.setVisibility(View.GONE);
                        }
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // cargar el layout del fragmento
        View view = inflater.inflate(R.layout.fragment_reunion, container, false);

        // En un fragment los findViewById se hacen sobre la vista del fragment
        etNomCliente = view.findViewById(R.id.etEscribirCliente2);
        etFechaReu = view.findViewById(R.id.etFechaReu);
        grpLugar = view.findViewById(R.id.grpLugar);
        txtConf = view.findViewById(R.id.txtConf);
        btnInvitar = view.findViewById(R.id.btnInvitar);

        // Fecha de la reunión: calendario en un DialogFragment propio (SelectorFechaDialog).
        // Aquí llega la fecha cuando se acepta el calendario; se registra con el FragmentManager del padre
        getParentFragmentManager().setFragmentResultListener(SelectorFechaDialog.CLAVE_FECHA_REUNION,
                getViewLifecycleOwner(),
                (clave, resultado) -> {
                    etFechaReu.setText(resultado.getString(SelectorFechaDialog.RESULTADO_FECHA));
                    etFechaReu.setError(null);
                });
        etFechaReu.setOnClickListener(v -> SelectorFechaDialog.nuevo(SelectorFechaDialog.CLAVE_FECHA_REUNION)
                .show(getParentFragmentManager(), "fecha_reunion"));

        // escoger si presencial u online y cambiar el color según lo que escoja
        RadioButton online = view.findViewById(R.id.online);
        RadioButton ofi = view.findViewById(R.id.ofi);
        grpLugar.setOnCheckedChangeListener((group, checked) -> {
            if (checked == R.id.online) {
                online.setTextColor(ContextCompat.getColor(requireContext(), R.color.orange));
                ofi.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
            }
            if (checked == R.id.ofi) {
                ofi.setTextColor(ContextCompat.getColor(requireContext(), R.color.red));
                online.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
            }
        });

        // Comprobar los campos y botón confirmar
        Button btnConfirmar = view.findViewById(R.id.btnReunion);
        btnConfirmar.setOnClickListener(v -> {
            boolean ok = true; // si algún campo falla, pasa a false
            if (etNomCliente.getText().toString().trim().isEmpty()) {
                etNomCliente.setError(getString(R.string.campo_obligatorio));
                ok = false;
            }
            if (etFechaReu.getText().toString().trim().isEmpty()) {
                etFechaReu.setError(getString(R.string.escoja_fecha));
                ok = false;
            }
            if (grpLugar.getCheckedRadioButtonId() == -1) {
                TextView txtLugar = view.findViewById(R.id.txtLugar);
                txtLugar.setError(getString(R.string.debe_seleccionar));
                ok = false;
            }

            if (!ok) {
                Toast.makeText(requireContext(), R.string.completar_campos, Toast.LENGTH_SHORT).show();
                return;
            }
            // abrimos la pantalla de confirmación esperando una respuesta
            launcher.launch(new Intent(requireContext(), ConfirmarReunion.class));
        });

        // btn Invitar a reunion
        btnInvitar.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), InvitacionCorreo.class)));

        // el mensaje de confirmación y el botón de invitar no se guardan solos, los recuperamos al girar
        if (savedInstanceState != null) {
            txtConf.setText(savedInstanceState.getString(ESTADO_MENSAJE, ""));
            btnInvitar.setVisibility(savedInstanceState.getInt(ESTADO_INVITAR, btnInvitar.getVisibility()));
        }

        return view;
    }

    // Se ejecuta justo antes de que Android modifique la pantalla al girar
    @Override
    public void onSaveInstanceState(@NonNull Bundle salida) {
        super.onSaveInstanceState(salida);
        salida.putString(ESTADO_MENSAJE, txtConf.getText().toString());
        salida.putInt(ESTADO_INVITAR, btnInvitar.getVisibility());
    }

    // context es la Activity a la que se pega el fragment: si implementa el callback, la guardamos
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof CallbackReunion) {
            callback = (CallbackReunion) context;
        }
    }

    // Soltamos la referencia a la Activity al despegarse
    @Override
    public void onDetach() {
        super.onDetach();
        callback = null;
    }
}
