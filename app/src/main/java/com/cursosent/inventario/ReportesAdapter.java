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

public class ReportesAdapter extends RecyclerView.Adapter<ReportesAdapter.ReporteViewHolder> {

    private List<Object> reportes;
    private Context context;

    public ReportesAdapter(List<Object> reportes) {
        this.reportes = reportes != null ? reportes : new ArrayList<>();
    }

    @NonNull
    @Override
    public ReporteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_reporte, parent, false);
        return new ReporteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReporteViewHolder holder, int position) {
        Object item = reportes.get(position);
        holder.bind(item);

        holder.cardView.setOnClickListener(v -> {
            if (item instanceof Solicitud) {
                mostrarDetalleSolicitud((Solicitud) item);
            } else if (item instanceof Devolucion) {
                mostrarDetalleDevolucion((Devolucion) item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportes.size();
    }

    public void updateReportes(List<Object> nuevosReportes) {
        this.reportes = nuevosReportes != null ? nuevosReportes : new ArrayList<>();
        notifyDataSetChanged();
    }

    private void mostrarDetalleSolicitud(Solicitud solicitud) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_detalle_reporte, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_detalle_reporte);
        TextView tvDetalle = dialogView.findViewById(R.id.tv_detalle_reporte);
        MaterialButton btnCerrar = dialogView.findViewById(R.id.btn_cerrar_detalle_reporte);

        tvTitulo.setText("Detalle de Solicitud");
        tvDetalle.setText(String.format(
                "📋 INFORMACIÓN DE LA SOLICITUD\n\n" +
                        "👤 Instructor: %s (%s)\n" +
                        "📧 Email: %s\n\n" +
                        "📱 Equipo: %s - %s %s\n" +
                        "🔢 Cantidad solicitada: %d\n\n" +
                        "📅 Fecha solicitud: %s\n" +
                        "⚡ Estado: %s\n" +
                        "🔄 Devuelto: %s\n" +
                        "%s\n" +
                        "📝 Observaciones: %s",
                solicitud.getNombreInstructor(),
                solicitud.getCodigoInstructor(),
                solicitud.getEmailInstructor(),
                solicitud.getTipoEquipo(),
                solicitud.getMarcaEquipo(),
                solicitud.getModeloEquipo(),
                solicitud.getCantidadSolicitada(),
                solicitud.getFechaSolicitud(),
                solicitud.getEstado(),
                solicitud.isDevuelto() ? "Sí" : "No",
                solicitud.isDevuelto() ? "📅 Fecha devolución: " + solicitud.getFechaDevolucion() : "",
                solicitud.getObservaciones() != null ? solicitud.getObservaciones() : "Ninguna"));

        AlertDialog dialog = builder.create();
        dialog.show();

        btnCerrar.setOnClickListener(v -> dialog.dismiss());
    }

    private void mostrarDetalleDevolucion(Devolucion devolucion) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_detalle_reporte, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_detalle_reporte);
        TextView tvDetalle = dialogView.findViewById(R.id.tv_detalle_reporte);
        MaterialButton btnCerrar = dialogView.findViewById(R.id.btn_cerrar_detalle_reporte);

        tvTitulo.setText("Detalle de Devolución");
        tvDetalle.setText(String.format(
                "🔄 INFORMACIÓN DE LA DEVOLUCIÓN\n\n" +
                        "👤 Instructor: %s (%s)\n" +
                        "📧 Email: %s\n\n" +
                        "📱 Equipo: %s - %s %s\n" +
                        "🔢 Cantidad devuelta: %d\n\n" +
                        "📅 Fecha solicitud: %s\n" +
                        "📅 Fecha devolución: %s\n" +
                        "✅ Estado: Devuelto\n\n" +
                        "📝 Observaciones: %s",
                devolucion.getNombreInstructor(),
                devolucion.getCodigoInstructor(),
                devolucion.getEmailInstructor(),
                devolucion.getTipoEquipo(),
                devolucion.getMarcaEquipo(),
                devolucion.getModeloEquipo(),
                devolucion.getCantidadDevuelta(),
                devolucion.getFechaSolicitud(),
                devolucion.getFechaDevolucion(),
                devolucion.getObservaciones() != null ? devolucion.getObservaciones() : "Ninguna"));

        AlertDialog dialog = builder.create();
        dialog.show();

        btnCerrar.setOnClickListener(v -> dialog.dismiss());
    }

    class ReporteViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvTipoMovimiento;
        private TextView tvInstructor;
        private TextView tvEquipo;
        private TextView tvCantidad;
        private TextView tvFecha;
        private TextView tvEstado;
        private View indicadorTipo;

        public ReporteViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardReporte);
            tvTipoMovimiento = itemView.findViewById(R.id.tvTipoMovimiento);
            tvInstructor = itemView.findViewById(R.id.tvInstructorReporte);
            tvEquipo = itemView.findViewById(R.id.tvEquipoReporte);
            tvCantidad = itemView.findViewById(R.id.tvCantidadReporte);
            tvFecha = itemView.findViewById(R.id.tvFechaReporte);
            tvEstado = itemView.findViewById(R.id.tvEstadoReporte);
            indicadorTipo = itemView.findViewById(R.id.indicadorTipo);
        }

        public void bind(Object item) {
            if (item instanceof Solicitud) {
                Solicitud solicitud = (Solicitud) item;

                tvTipoMovimiento.setText("📋 SOLICITUD");
                tvTipoMovimiento.setTextColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark));

                tvInstructor.setText("Instructor: " + solicitud.getNombreInstructor());
                tvEquipo.setText(String.format("Equipo: %s - %s %s",
                        solicitud.getTipoEquipo(),
                        solicitud.getMarcaEquipo(),
                        solicitud.getModeloEquipo()));

                tvCantidad.setText("Cantidad: " + solicitud.getCantidadSolicitada());
                tvFecha.setText("Fecha: " + solicitud.getFechaSolicitud());

                tvEstado.setText("Estado: " + solicitud.getEstado());

                switch (solicitud.getEstado().toLowerCase()) {
                    case "aprobada":
                        tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
                        break;
                    case "rechazada":
                        tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                        break;
                    case "pendiente":
                        tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
                        break;
                    default:
                        tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
                        break;
                }

                indicadorTipo.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark));

            } else if (item instanceof Devolucion) {
                Devolucion devolucion = (Devolucion) item;

                tvTipoMovimiento.setText("🔄 DEVOLUCIÓN");
                tvTipoMovimiento.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));

                tvInstructor.setText("Instructor: " + devolucion.getNombreInstructor());
                tvEquipo.setText(String.format("Equipo: %s - %s %s",
                        devolucion.getTipoEquipo(),
                        devolucion.getMarcaEquipo(),
                        devolucion.getModeloEquipo()));

                tvCantidad.setText("Cantidad: " + devolucion.getCantidadDevuelta());
                tvFecha.setText("Fecha: " + devolucion.getFechaDevolucion());

                tvEstado.setText("Estado: Devuelto");
                tvEstado.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));

                indicadorTipo.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            }

            cardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.background_light));
        }
    }
}
