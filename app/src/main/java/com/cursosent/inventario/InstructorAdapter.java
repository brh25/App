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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class InstructorAdapter extends RecyclerView.Adapter<InstructorAdapter.InstructorViewHolder> {

    private List<Instructor> listaInstructores;
    private Context context;
    private String codigoUsuario;

    public InstructorAdapter(List<Instructor> listaInstructores) {
        this.listaInstructores = listaInstructores;
    }

    public void setCodigoUsuario(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    @NonNull
    @Override
    public InstructorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_instructor, parent, false);
        return new InstructorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorViewHolder holder, int position) {
        Instructor instructor = listaInstructores.get(position);
        holder.bind(instructor);
        holder.itemView.setOnClickListener(v -> mostrarDialogoOpciones(instructor, position));
    }

    @Override
    public int getItemCount() {
        return listaInstructores.size();
    }

    private void mostrarDialogoOpciones(Instructor instructor, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_admin_virification, null);
        builder.setView(dialogView);

        TextView tvQuestion = dialogView.findViewById(R.id.tv_question);
        MaterialButton btnEdit = dialogView.findViewById(R.id.btn_edit);
        MaterialButton btnDelete = dialogView.findViewById(R.id.btn_delete);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);

        tvQuestion.setText("¿Qué desea hacer con " + instructor.getNombres() + " " + instructor.getApellidos() + "?");

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.show();

        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            editarInstructor(instructor);
        });

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarDialogoConfirmacion(instructor, position);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    private void editarInstructor(Instructor instructor) {
        Intent intent = new Intent(context, Agregar_instructor_Activity.class);
        intent.putExtra("CODIGO_USUARIO", codigoUsuario);
        intent.putExtra("MODO_EDICION", true);
        intent.putExtra("INSTRUCTOR_ID", instructor.getId());
        intent.putExtra("INSTRUCTOR_NOMBRES", instructor.getNombres());
        intent.putExtra("INSTRUCTOR_APELLIDOS", instructor.getApellidos());
        intent.putExtra("INSTRUCTOR_CORREO", instructor.getCorreo());
        intent.putExtra("INSTRUCTOR_DNI", instructor.getDni());
        intent.putExtra("INSTRUCTOR_TELEFONO", instructor.getTelefono());
        intent.putExtra("INSTRUCTOR_DIRECCION", instructor.getDireccion());
        intent.putExtra("INSTRUCTOR_ESPECIALIDAD", instructor.getEspecialidad());
        context.startActivity(intent);
    }

    private void mostrarDialogoConfirmacion(Instructor instructor, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("¿Está seguro de que desea eliminar al instructor " +
                instructor.getNombres() + " " + instructor.getApellidos() + "?");

        builder.setPositiveButton("Eliminar", (dialog, which) -> {
            eliminarInstructor(instructor, position);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void eliminarInstructor(Instructor instructor, int position) {
        if (codigoUsuario == null || instructor.getId() == null) {
            Toast.makeText(context, "Error: Datos insuficientes para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference();

        databaseReference.child("usuarios")
                .child(codigoUsuario)
                .child("instructores")
                .child(instructor.getId())
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(context, "Instructor eliminado correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Error al eliminar instructor: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    public static class InstructorViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombre;
        private TextView tvCorreo;
        private TextView tvDni;
        private TextView tvTelefono;
        private TextView tvEspecialidad;

        public InstructorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreInstructor);
            tvCorreo = itemView.findViewById(R.id.tvCorreoInstructor);
            tvDni = itemView.findViewById(R.id.tvDniInstructor);
            tvTelefono = itemView.findViewById(R.id.tvTelefonoInstructor);
            tvEspecialidad = itemView.findViewById(R.id.tvEspecialidadInstructor);
        }

        public void bind(Instructor instructor) {
            tvNombre.setText(instructor.getNombreCompleto());
            tvCorreo.setText("Correo: " + instructor.getCorreo());
            tvDni.setText("DNI: " + instructor.getDni());
            tvTelefono.setText("Teléfono: " + instructor.getTelefono());
            tvEspecialidad.setText("Especialidad: " + instructor.getEspecialidad());
        }
    }
}
