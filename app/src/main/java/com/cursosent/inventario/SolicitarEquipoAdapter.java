package com.cursosent.inventario;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SolicitarEquipoAdapter extends RecyclerView.Adapter<SolicitarEquipoAdapter.EquipoViewHolder> {

    public interface OnSolicitarEquipoListener {
        void solicitarEquipo(Equipo equipo, int cantidad, String fechaDevolucion);
    }

    private List<Equipo> equipos;
    private List<Equipo> equiposFiltrados;
    private Context context;
    private OnSolicitarEquipoListener listener;

    public SolicitarEquipoAdapter(List<Equipo> equipos, OnSolicitarEquipoListener listener) {
        this.equipos = equipos != null ? equipos : new ArrayList<>();
        this.equiposFiltrados = new ArrayList<>(this.equipos);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EquipoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_equipo_solicitar, parent, false);
        return new EquipoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipoViewHolder holder, int position) {
        Equipo equipo = equiposFiltrados.get(position);
        holder.bind(equipo);

        holder.cardView.setOnClickListener(v -> {
            mostrarDialogoSolicitud(equipo);
        });
    }

    @Override
    public int getItemCount() {
        return equiposFiltrados.size();
    }

    public void updateEquipos(List<Equipo> nuevosEquipos) {
        this.equipos = nuevosEquipos != null ? nuevosEquipos : new ArrayList<>();
        this.equiposFiltrados = new ArrayList<>(this.equipos);
        notifyDataSetChanged();
    }

    public void filtrar(String texto) {
        equiposFiltrados.clear();

        if (texto.isEmpty()) {
            equiposFiltrados.addAll(equipos);
        } else {
            String textoBusqueda = texto.toLowerCase().trim();
            for (Equipo equipo : equipos) {
                if (equipo.getTipo().toLowerCase().contains(textoBusqueda) ||
                        equipo.getMarca().toLowerCase().contains(textoBusqueda) ||
                        equipo.getModelo().toLowerCase().contains(textoBusqueda)) {
                    equiposFiltrados.add(equipo);
                }
            }
        }
        notifyDataSetChanged();
    }

    private void mostrarDialogoSolicitud(Equipo equipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_solicitar_equipo, null);
        builder.setView(dialogView);

        TextView tvTitulo = dialogView.findViewById(R.id.tv_titulo_solicitud);
        TextView tvDisponible = dialogView.findViewById(R.id.tv_cantidad_disponible);
        EditText etCantidad = dialogView.findViewById(R.id.et_cantidad_solicitar);
        TextInputEditText etFechaDevolucion = dialogView.findViewById(R.id.et_fecha_devolucion);
        MaterialButton btnSolicitar = dialogView.findViewById(R.id.btn_solicitar);
        MaterialButton btnCancelar = dialogView.findViewById(R.id.btn_cancelar_solicitud);

        tvTitulo.setText("Solicitar: " + equipo.getTipo() + " - " + equipo.getMarca());
        tvDisponible.setText("Cantidad disponible: " + equipo.getCantidad());

        etFechaDevolucion.setOnClickListener(v -> mostrarDatePicker(etFechaDevolucion));

        AlertDialog dialog = builder.create();
        dialog.show();

        btnSolicitar.setOnClickListener(v -> {
            String cantidadStr = etCantidad.getText().toString().trim();
            String fechaDevolucion = etFechaDevolucion.getText().toString().trim();

            if (cantidadStr.isEmpty()) {
                Toast.makeText(context, "Ingrese la cantidad", Toast.LENGTH_SHORT).show();
                return;
            }

            if (fechaDevolucion.isEmpty()) {
                Toast.makeText(context, "Seleccione la fecha de devolución", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int cantidad = Integer.parseInt(cantidadStr);
                if (cantidad <= 0) {
                    Toast.makeText(context, "Ingrese cantidad de equipos correcta", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!esFechaValida(fechaDevolucion)) {
                    Toast.makeText(context, "La fecha de devolución debe ser posterior a hoy", Toast.LENGTH_SHORT).show();
                    return;
                }

                dialog.dismiss();
                if (listener != null) {
                    listener.solicitarEquipo(equipo, cantidad, fechaDevolucion);
                }
            } catch (NumberFormatException e) {
                Toast.makeText(context, "Ingrese cantidad de equipos correcta", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
    }

    private void mostrarDatePicker(TextInputEditText etFecha) {
        Calendar calendar = Calendar.getInstance();
        int año = calendar.get(Calendar.YEAR);
        int mes = calendar.get(Calendar.MONTH);
        int dia = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    Calendar fechaSeleccionada = Calendar.getInstance();
                    fechaSeleccionada.set(year, month, dayOfMonth);

                    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    String fechaFormateada = formatter.format(fechaSeleccionada.getTime());

                    etFecha.setText(fechaFormateada);
                },
                año, mes, dia
        );

        calendar.add(Calendar.DAY_OF_MONTH, 1);
        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());

        datePickerDialog.show();
    }

    private boolean esFechaValida(String fecha) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date fechaDevolucion = formatter.parse(fecha);
            Date hoy = new Date();

            Calendar calHoy = Calendar.getInstance();
            calHoy.setTime(hoy);
            calHoy.set(Calendar.HOUR_OF_DAY, 0);
            calHoy.set(Calendar.MINUTE, 0);
            calHoy.set(Calendar.SECOND, 0);
            calHoy.set(Calendar.MILLISECOND, 0);

            return fechaDevolucion.after(calHoy.getTime());
        } catch (Exception e) {
            return false;
        }
    }

    class EquipoViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvTipoMarca;
        private TextView tvModelo;
        private TextView tvEstado;
        private TextView tvUbicacion;
        private TextView tvCantidad;

        public EquipoViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardEquipoSolicitar);
            tvTipoMarca = itemView.findViewById(R.id.tvTipoMarcaSolicitar);
            tvModelo = itemView.findViewById(R.id.tvModeloSolicitar);
            tvEstado = itemView.findViewById(R.id.tvEstadoSolicitar);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacionSolicitar);
            tvCantidad = itemView.findViewById(R.id.tvCantidadSolicitar);
        }

        public void bind(Equipo equipo) {
            tvTipoMarca.setText(String.format("%s - %s", equipo.getTipo(), equipo.getMarca()));
            tvModelo.setText("Modelo: " + equipo.getModelo());
            tvEstado.setText("Estado: " + equipo.getEstado());
            tvUbicacion.setText("Ubicación: " + equipo.getUbicacion());
            tvCantidad.setText("Disponible: " + equipo.getCantidad());
        }
    }
}
