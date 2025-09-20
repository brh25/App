package com.cursosent.inventario;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class DevolucionesAdminAdapter extends RecyclerView.Adapter<DevolucionesAdminAdapter.DevolucionViewHolder> {

    private List<Devolucion> devoluciones;
    private List<Devolucion> devolucionesFiltradas;
    private Context context;

    public DevolucionesAdminAdapter(List<Devolucion> devoluciones) {
        this.devoluciones = devoluciones != null ? devoluciones : new ArrayList<>();
        this.devolucionesFiltradas = new ArrayList<>(this.devoluciones);
    }

    @NonNull
    @Override
    public DevolucionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_devolucion_admin, parent, false);
        return new DevolucionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DevolucionViewHolder holder, int position) {
        Devolucion devolucion = devolucionesFiltradas.get(position);
        holder.bind(devolucion);

        holder.cardView.setOnClickListener(v -> {
            mostrarDetalleDevolucion(devolucion);
        });
    }

    @Override
    public int getItemCount() {
        return devolucionesFiltradas.size();
    }

    public void updateDevoluciones(List<Devolucion> nuevasDevoluciones) {
        this.devoluciones = nuevasDevoluciones != null ? nuevasDevoluciones : new ArrayList<>();
        this.devolucionesFiltradas = new ArrayList<>(this.devoluciones);
        notifyDataSetChanged();
    }

    public void filtrar(String texto) {
        devolucionesFiltradas.clear();

        if (texto.isEmpty()) {
            devolucionesFiltradas.addAll(devoluciones);
        } else {
            String textoBusqueda = texto.toLowerCase().trim();
            for (Devolucion devolucion : devoluciones) {
                if (devolucion.getNombreInstructor().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getCodigoInstructor().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getTipoEquipo().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getMarcaEquipo().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getModeloEquipo().toLowerCase().contains(textoBusqueda)) {
                    devolucionesFiltradas.add(devolucion);
                }
            }
        }
        notifyDataSetChanged();
    }

    private void mostrarDetalleDevolucion(Devolucion devolucion) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_detalle_devolucion, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_detalle);
        TextView tvDetalle = dialogView.findViewById(R.id.tv_detalle_completo);
        MaterialButton btnCerrar = dialogView.findViewById(R.id.btn_cerrar_detalle);

        tvTitulo.setText("Detalle de Devolución");
        tvDetalle.setText(String.format(
                "Instructor: %s (%s)\n" +
                        "Email: %s\n\n" +
                        "Equipo: %s - %s %s\n" +
                        "Cantidad devuelta: %d\n\n" +
                        "Fecha solicitud: %s\n" +
                        "Fecha devolución: %s\n\n" +
                        "Observaciones: %s",
                devolucion.getNombreInstructor(),
                devolucion.getCodigoInstructor(),
                devolucion.getEmailInstructor(),
                devolucion.getTipoEquipo(),
                devolucion.getMarcaEquipo(),
                devolucion.getModeloEquipo(),
                devolucion.getCantidadDevuelta(),
                devolucion.getFechaSolicitud(),
                devolucion.getFechaDevolucion(),
                devolucion.getObservaciones()));

        AlertDialog dialog = builder.create();
        dialog.show();

        btnCerrar.setOnClickListener(v -> dialog.dismiss());
    }

    class DevolucionViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvInstructor;
        private TextView tvEquipo;
        private TextView tvCantidad;
        private TextView tvFechaDevolucion;
        private TextView tvEstado;

        public DevolucionViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardDevolucionAdmin);
            tvInstructor = itemView.findViewById(R.id.tvInstructorDevolucion);
            tvEquipo = itemView.findViewById(R.id.tvEquipoDevolucionAdmin);
            tvCantidad = itemView.findViewById(R.id.tvCantidadDevolucionAdmin);
            tvFechaDevolucion = itemView.findViewById(R.id.tvFechaDevolucionAdmin);
            tvEstado = itemView.findViewById(R.id.tvEstadoDevolucionAdmin);
        }

        public void bind(Devolucion devolucion) {
            tvInstructor.setText("Instructor: " + devolucion.getNombreInstructor());
            tvEquipo.setText(String.format("Equipo: %s - %s %s",
                    devolucion.getTipoEquipo(),
                    devolucion.getMarcaEquipo(),
                    devolucion.getModeloEquipo()));

            tvCantidad.setText("Cantidad: " + devolucion.getCantidadDevuelta());
            tvFechaDevolucion.setText("Devuelto: " + devolucion.getFechaDevolucion());

            tvEstado.setText("Estado: Devuelto");
            tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.background_light));
        }
    }
}
