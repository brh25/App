package com.cursosent.inventario;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MisSolicitudesAdapter extends RecyclerView.Adapter<MisSolicitudesAdapter.SolicitudViewHolder> {

    private List<Solicitud> solicitudes;
    private Context context;

    public MisSolicitudesAdapter(List<Solicitud> solicitudes) {
        this.solicitudes = solicitudes != null ? solicitudes : new ArrayList<>();
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_mi_solicitud, parent, false);
        return new SolicitudViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        Solicitud solicitud = solicitudes.get(position);
        holder.bind(solicitud);
    }

    @Override
    public int getItemCount() {
        return solicitudes.size();
    }

    public void updateSolicitudes(List<Solicitud> nuevasSolicitudes) {
        this.solicitudes = nuevasSolicitudes != null ? nuevasSolicitudes : new ArrayList<>();
        notifyDataSetChanged();
    }

    class SolicitudViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvEquipo;
        private TextView tvCantidad;
        private TextView tvFecha;
        private TextView tvFechaDevolucion;
        private TextView tvEstado;
        private TextView tvObservaciones;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardMiSolicitud);
            tvEquipo = itemView.findViewById(R.id.tvEquipoSolicitado);
            tvCantidad = itemView.findViewById(R.id.tvCantidadSolicitada);
            tvFecha = itemView.findViewById(R.id.tvFechaSolicitud);
            tvFechaDevolucion = itemView.findViewById(R.id.tvFechaDevolucionSolicitud);
            tvEstado = itemView.findViewById(R.id.tvEstadoSolicitud);
            tvObservaciones = itemView.findViewById(R.id.tvObservacionesSolicitud);
        }

        public void bind(Solicitud solicitud) {
            tvEquipo.setText(String.format("%s - %s %s",
                    solicitud.getTipoEquipo(),
                    solicitud.getMarcaEquipo(),
                    solicitud.getModeloEquipo()));

            tvCantidad.setText("Cantidad: " + solicitud.getCantidadSolicitada());
            tvFecha.setText("Fecha solicitud: " + solicitud.getFechaSolicitud());

            if (solicitud.getFechaDevolucion() != null && !solicitud.getFechaDevolucion().trim().isEmpty()) {
                tvFechaDevolucion.setVisibility(View.VISIBLE);
                tvFechaDevolucion.setText("Fecha devolución: " + solicitud.getFechaDevolucion());
            } else {
                tvFechaDevolucion.setVisibility(View.GONE);
            }

            String estado = solicitud.getEstado();
            tvEstado.setText("Estado: " + estado);

            switch (estado) {
                case "PENDIENTE":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
                    break;
                case "APROBADA":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
                    break;
                case "RECHAZADA":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                    break;
                default:
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.black));
                    break;
            }

            if (solicitud.getObservaciones() != null && !solicitud.getObservaciones().trim().isEmpty()) {
                tvObservaciones.setVisibility(View.VISIBLE);
                tvObservaciones.setText("Observaciones: " + solicitud.getObservaciones());
            } else {
                tvObservaciones.setVisibility(View.GONE);
            }
        }
    }
}
