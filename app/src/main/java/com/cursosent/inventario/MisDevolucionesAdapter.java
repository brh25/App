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

public class MisDevolucionesAdapter extends RecyclerView.Adapter<MisDevolucionesAdapter.DevolucionViewHolder> {

    public interface OnDevolucionListener {
        void onDevolver(Solicitud solicitud, String observaciones);
    }

    private List<Solicitud> devoluciones;
    private Context context;
    private OnDevolucionListener listener;

    public MisDevolucionesAdapter(List<Solicitud> devoluciones, OnDevolucionListener listener) {
        this.devoluciones = devoluciones != null ? devoluciones : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public DevolucionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_mi_devolucion, parent, false);
        return new DevolucionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DevolucionViewHolder holder, int position) {
        Solicitud solicitud = devoluciones.get(position);
        holder.bind(solicitud);
        holder.cardView.setOnClickListener(v -> mostrarDialogoDevolucion(solicitud));
    }

    @Override
    public int getItemCount() {
        return devoluciones.size();
    }

    public void updateDevoluciones(List<Solicitud> nuevasDevoluciones) {
        this.devoluciones = nuevasDevoluciones != null ? nuevasDevoluciones : new ArrayList<>();
        notifyDataSetChanged();
    }

    private void mostrarDialogoDevolucion(Solicitud solicitud) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_devolver_equipo, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_devolucion);
        TextView tvDetalle = dialogView.findViewById(R.id.tv_detalle_devolucion);
        EditText etObservaciones = dialogView.findViewById(R.id.et_observaciones_devolucion);
        MaterialButton btnDevolver = dialogView.findViewById(R.id.btn_devolver);
        MaterialButton btnCancelar = dialogView.findViewById(R.id.btn_cancelar_devolucion);

        tvTitulo.setText("Devolver Equipo");
        tvDetalle.setText(String.format("Equipo: %s - %s %s\nCantidad: %d\nFecha solicitud: %s",
                solicitud.getTipoEquipo(),
                solicitud.getMarcaEquipo(),
                solicitud.getModeloEquipo(),
                solicitud.getCantidadSolicitada(),
                solicitud.getFechaSolicitud()));

        AlertDialog dialog = builder.create();
        dialog.show();

        btnDevolver.setOnClickListener(v -> {
            String observaciones = etObservaciones.getText().toString().trim();
            dialog.dismiss();
            if (listener != null) {
                listener.onDevolver(solicitud, observaciones.isEmpty() ? "Sin observaciones" : observaciones);
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    class DevolucionViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvEquipo;
        private TextView tvCantidad;
        private TextView tvFechaSolicitud;
        private TextView tvFechaAprobacion;
        private TextView tvEstado;

        public DevolucionViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardMiDevolucion);
            tvEquipo = itemView.findViewById(R.id.tvEquipoDevolver);
            tvCantidad = itemView.findViewById(R.id.tvCantidadDevolver);
            tvFechaSolicitud = itemView.findViewById(R.id.tvFechaSolicitudDevolver);
            tvFechaAprobacion = itemView.findViewById(R.id.tvFechaAprobacion);
            tvEstado = itemView.findViewById(R.id.tvEstadoDevolver);
        }

        public void bind(Solicitud solicitud) {
            tvEquipo.setText(String.format("%s - %s %s",
                    solicitud.getTipoEquipo(),
                    solicitud.getMarcaEquipo(),
                    solicitud.getModeloEquipo()));
            tvCantidad.setText("Cantidad: " + solicitud.getCantidadSolicitada());
            tvFechaSolicitud.setText("Fecha solicitud: " + solicitud.getFechaSolicitud());
            tvFechaAprobacion.setText("Aprobada: " + solicitud.getFechaSolicitud());
            tvEstado.setText("Estado: Pendiente de devolución");
            tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
            cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
        }
    }
}
