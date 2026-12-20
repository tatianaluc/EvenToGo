package es.ies.cm.dam2.pmdm.eventogo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import es.ies.cm.dam2.pmdm.eventogo.web.EventoWeb;

// Adapter del RecyclerView con los eventos que vienen de la web
//igual al otro pero con el Glide para la imagen
public class EventosWebAdapter extends RecyclerView.Adapter<EventosWebAdapter.EventoWebViewHolder> {

    // Interfaz para avisar a la pantalla de que han pulsado un evento
    // la pantalla es la que abre el detalle
    public interface OnEventoClick {
        void alPulsar(EventoWeb evento);
    }

    private final List<EventoWeb> eventos;
    private final OnEventoClick listener;

    public EventosWebAdapter(List<EventoWeb> eventos, OnEventoClick listener) {
        this.eventos = eventos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventoWebViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_evento_web, parent, false);
        return new EventoWebViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoWebViewHolder holder, int position) {
        EventoWeb evento = eventos.get(position);

        holder.txtNombre.setText(evento.getNombre());
        // Ejemplo de como queda "19/12/2026 · Recinto, Ciudad"
        holder.txtDetalle.setText(evento.getFechaApp() + " · " + evento.getLugarCompleto());

        // Glide descarga la imagen desde la URL en segundo plano y la pone en el ImageView.
        // Si no hay imagen o falla la descarga, se queda la portada "otro" de la app
        Glide.with(holder.itemView)
                .load(evento.getMiniatura())
                .placeholder(R.drawable.otro)
                .error(R.drawable.otro)
                .into(holder.imgWeb);

        holder.itemView.setOnClickListener(v -> listener.alPulsar(evento));
    }

    @Override
    public int getItemCount() {
        return eventos.size();
    }

    // Guarda las vistas de una tarjeta para no buscarlas con findViewById cada vez
    static class EventoWebViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgWeb;
        final TextView txtNombre;
        final TextView txtDetalle;

        EventoWebViewHolder(@NonNull View itemView) {
            super(itemView);
            imgWeb = itemView.findViewById(R.id.imgWeb);
            txtNombre = itemView.findViewById(R.id.txtNombreWeb);
            txtDetalle = itemView.findViewById(R.id.txtDetalleWeb);
        }
    }
}
