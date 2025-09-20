package com.cursosent.inventario;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SolicitudesAdapter extends RecyclerView.Adapter<SolicitudesAdapter.SolicitudViewHolder> {

    public interface OnSolicitudActionListener {
        void onAprobarSolicitud(Solicitud solicitud, String observaciones);
        void onRechazarSolicitud(Solicitud solicitud, String motivo);
    }

    private List<Solicitud> solicitudes;
    private Context context;
    private OnSolicitudActionListener listener;

    public SolicitudesAdapter(List<Solicitud> solicitudes, OnSolicitudActionListener listener) {
        this.solicitudes = solicitudes != null ? solicitudes : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_solicitud_admin, parent, false);
        return new SolicitudViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        Solicitud solicitud = solicitudes.get(position);
        holder.bind(solicitud);

        if ("PENDIENTE".equals(solicitud.getEstado())) {
            holder.cardView.setOnClickListener(v -> mostrarDialogoAcciones(solicitud));
        } else {
            holder.cardView.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return solicitudes.size();
    }

    public void updateSolicitudes(List<Solicitud> nuevasSolicitudes) {
        this.solicitudes = nuevasSolicitudes != null ? nuevasSolicitudes : new ArrayList<>();
        notifyDataSetChanged();
    }

    private void mostrarDialogoAcciones(Solicitud solicitud) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_gestionar_solicitud, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_gestion);
        TextView tvDetalle = dialogView.findViewById(R.id.tv_detalle_solicitud);
        TextView tvFechaDevolucion = dialogView.findViewById(R.id.tv_fecha_devolucion_detalle);
        MaterialButton btnAprobar = dialogView.findViewById(R.id.btn_aprobar);
        MaterialButton btnRechazar = dialogView.findViewById(R.id.btn_rechazar);
        MaterialButton btnCancelar = dialogView.findViewById(R.id.btn_cancelar_gestion);

        tvTitulo.setText("Gestionar Solicitud");
        tvDetalle.setText(String.format("Instructor: %s\nEquipo: %s - %s %s\nCantidad: %d\nFecha: %s",
                solicitud.getNombreInstructor(),
                solicitud.getTipoEquipo(),
                solicitud.getMarcaEquipo(),
                solicitud.getModeloEquipo(),
                solicitud.getCantidadSolicitada(),
                solicitud.getFechaSolicitud()));

        if (solicitud.getFechaDevolucion() != null && !solicitud.getFechaDevolucion().trim().isEmpty()) {
            tvFechaDevolucion.setText("Fecha devolución: " + solicitud.getFechaDevolucion());
        } else {
            tvFechaDevolucion.setText("Fecha devolución: No especificada");
        }

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAprobar.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarDialogoObservaciones(solicitud, true);
        });

        btnRechazar.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarDialogoObservaciones(solicitud, false);
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    private void mostrarDialogoObservaciones(Solicitud solicitud, boolean aprobar) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_observaciones, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_observaciones);
        EditText etObservaciones = dialogView.findViewById(R.id.et_observaciones);
        MaterialButton btnConfirmar = dialogView.findViewById(R.id.btn_confirmar_accion);
        MaterialButton btnCancelar = dialogView.findViewById(R.id.btn_cancelar_observaciones);

        tvTitulo.setText(aprobar ? "Aprobar Solicitud" : "Rechazar Solicitud");
        etObservaciones.setHint(aprobar ? "Observaciones (opcional)" : "Motivo del rechazo (opcional)");

        AlertDialog dialog = builder.create();
        dialog.show();

        btnConfirmar.setOnClickListener(v -> {
            String texto = etObservaciones.getText().toString().trim();
            dialog.dismiss();

            if (aprobar) {
                if (listener != null) listener.onAprobarSolicitud(solicitud, texto);
            } else {
                if (listener != null) listener.onRechazarSolicitud(solicitud, texto.isEmpty() ? "Sin motivo especificado" : texto);
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    class SolicitudViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvInstructor, tvEquipo, tvCantidad, tvFecha, tvFechaDevolucion, tvEstado, tvObservaciones;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardSolicitudAdmin);
            tvInstructor = itemView.findViewById(R.id.tvInstructorSolicitud);
            tvEquipo = itemView.findViewById(R.id.tvEquipoSolicitudAdmin);
            tvCantidad = itemView.findViewById(R.id.tvCantidadSolicitudAdmin);
            tvFecha = itemView.findViewById(R.id.tvFechaSolicitudAdmin);
            tvFechaDevolucion = itemView.findViewById(R.id.tvFechaDevolucionAdmin);
            tvEstado = itemView.findViewById(R.id.tvEstadoSolicitudAdmin);
            tvObservaciones = itemView.findViewById(R.id.tvObservacionesAdmin);
        }

        public void bind(Solicitud solicitud) {
            tvInstructor.setText("Instructor: " + solicitud.getNombreInstructor());
            tvEquipo.setText(String.format("Equipo: %s - %s %s",
                    solicitud.getTipoEquipo(),
                    solicitud.getMarcaEquipo(),
                    solicitud.getModeloEquipo()));

            tvCantidad.setText("Cantidad: " + solicitud.getCantidadSolicitada());
            tvFecha.setText("Fecha: " + solicitud.getFechaSolicitud());

            if (solicitud.getFechaDevolucion() != null && !solicitud.getFechaDevolucion().trim().isEmpty()) {
                tvFechaDevolucion.setVisibility(View.VISIBLE);
                tvFechaDevolucion.setText("Fecha devolución: " + solicitud.getFechaDevolucion());
            } else {
                tvFechaDevolucion.setVisibility(View.VISIBLE);
                tvFechaDevolucion.setText("Fecha devolución: No especificada");
            }

            String estado = solicitud.getEstado();
            tvEstado.setText("Estado: " + estado);

            switch (estado) {
                case "PENDIENTE":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
                    cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
                    break;
                case "APROBADA":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
                    cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.background_light));
                    break;
                case "RECHAZADA":
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                    cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.background_light));
                    break;
                default:
                    tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.black));
                    cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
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
