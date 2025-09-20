package com.cursosent.inventario;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.EquipoViewHolder> {

    private List<Equipo> equipos;
    private List<Equipo> equiposFiltrados;
    private Context context;
    private String codigoUsuario;
    private boolean modoInstructor = false;

    public EquipoAdapter(List<Equipo> equipos) {
        this.equipos = equipos != null ? equipos : new ArrayList<>();
        this.equiposFiltrados = new ArrayList<>(this.equipos);
    }

    public void setCodigoUsuario(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    public void setModoInstructor(boolean modoInstructor) {
        this.modoInstructor = modoInstructor;
    }

    @NonNull
    @Override
    public EquipoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_equipo, parent, false);
        return new EquipoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipoViewHolder holder, int position) {
        Equipo equipo = equiposFiltrados.get(position);
        holder.bind(equipo);

        if (!modoInstructor) {
            holder.cardView.setOnClickListener(v -> {
                mostrarDialogoOpciones(equipo, position);
            });
        } else {
            holder.cardView.setOnClickListener(null);
            holder.cardView.setClickable(false);
        }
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

    private void mostrarDialogoOpciones(Equipo equipo, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_admin_virification, null);
        builder.setView(dialogView);

        TextView tvQuestion = dialogView.findViewById(R.id.tv_question);
        MaterialButton btnEdit = dialogView.findViewById(R.id.btn_edit);
        MaterialButton btnDelete = dialogView.findViewById(R.id.btn_delete);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);

        tvQuestion.setText("¿Qué desea hacer con " + equipo.getTipo() + " - " + equipo.getMarca() + "?");

        AlertDialog dialog = builder.create();
        dialog.show();

        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            editarEquipo(equipo);
        });

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarDialogoConfirmacion(equipo, position);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    private void editarEquipo(Equipo equipo) {
        Intent intent = new Intent(context, Agregar_EquipoActivity.class);
        intent.putExtra("CODIGO_USUARIO", codigoUsuario);
        intent.putExtra("MODO_EDICION", true);
        intent.putExtra("EQUIPO_ID", equipo.getId());
        intent.putExtra("EQUIPO_TIPO", equipo.getTipo());
        intent.putExtra("EQUIPO_MARCA", equipo.getMarca());
        intent.putExtra("EQUIPO_MODELO", equipo.getModelo());
        intent.putExtra("EQUIPO_ESTADO", equipo.getEstado());
        intent.putExtra("EQUIPO_UBICACION", equipo.getUbicacion());
        intent.putExtra("EQUIPO_CANTIDAD", equipo.getCantidad());
        context.startActivity(intent);
    }

    private void mostrarDialogoConfirmacion(Equipo equipo, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("¿Está seguro de que desea eliminar el equipo " +
                equipo.getTipo() + " - " + equipo.getMarca() + " " + equipo.getModelo() + "?");

        builder.setPositiveButton("Eliminar", (dialog, which) -> {
            eliminarEquipo(equipo, position);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void eliminarEquipo(Equipo equipo, int position) {
        if (codigoUsuario == null || equipo.getId() == null) {
            Toast.makeText(context, "Error: Datos insuficientes para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("equipos");

        databaseReference.child(equipo.getId())
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(context, "Equipo eliminado correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error al eliminar equipo: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    class EquipoViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvTipoMarca;
        private TextView tvModelo;
        private TextView tvEstado;
        private TextView tvUbicacion;
        private TextView tvCantidad;
        private TextView tvFecha;

        public EquipoViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardEquipo);
            tvTipoMarca = itemView.findViewById(R.id.tvTipoMarca);
            tvModelo = itemView.findViewById(R.id.tvModelo);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacion);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }

        public void bind(Equipo equipo) {
            tvTipoMarca.setText(String.format("%s - %s", equipo.getTipo(), equipo.getMarca()));
            tvModelo.setText("Modelo: " + equipo.getModelo());
            tvEstado.setText("Estado: " + equipo.getEstado());
            tvUbicacion.setText("Ubicación: " + equipo.getUbicacion());
            tvCantidad.setText("Cantidad: " + equipo.getCantidad());
            tvFecha.setText("Registrado: " + equipo.getFechaRegistro());
        }
    }
}
