package com.cursosent.inventario;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Agregar_instructor_Activity extends AppCompatActivity {

    private EditText etNombres, etApellidos, etCorreo, etDni, etTelefono, etDireccion, etEspecialidad;
    private Button btnGuardar;
    private TextView tvUidInstructor, tvTitulo;
    private DatabaseReference databaseReference;
    private String codigoUsuario;
    private String uidInstructor;
    private boolean modoEdicion = false;
    private String instructorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar_instructor);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseReference = FirebaseDatabase.getInstance().getReference();

        getIntentData();
        initViews();
        setupUI();
        setupListeners();
    }

    private void getIntentData() {
        codigoUsuario = getIntent().getStringExtra("CODIGO_USUARIO");
        modoEdicion = getIntent().getBooleanExtra("MODO_EDICION", false);

        if (modoEdicion) {
            instructorId = getIntent().getStringExtra("INSTRUCTOR_ID");
        } else {
            uidInstructor = databaseReference.child("usuarios").child(codigoUsuario).child("instructores").push().getKey();
        }
    }

    private void initViews() {
        etNombres = findViewById(R.id.et_nombresins);
        etApellidos = findViewById(R.id.et_apellidosins);
        etCorreo = findViewById(R.id.et_correoinstructor);
        etDni = findViewById(R.id.et_dniinstructor);
        etTelefono = findViewById(R.id.et_telefonoinstructor);
        etDireccion = findViewById(R.id.et_direccioninstructor);
        etEspecialidad = findViewById(R.id.et_especialidadinstructor);
        btnGuardar = findViewById(R.id.btn_guardarinstructor);
        tvUidInstructor = findViewById(R.id.uid_instructor_l);

        try {
            tvTitulo = findViewById(R.id.tv_titulo);
        } catch (Exception e) {
            tvTitulo = null;
        }
    }

    private void setupUI() {
        if (modoEdicion) {
            if (tvTitulo != null) {
                tvTitulo.setText("Editar Instructor");
            }
            btnGuardar.setText("Actualizar");
            tvUidInstructor.setText("ID: " + instructorId);
            cargarDatosInstructor();
        } else {
            if (tvTitulo != null) {
                tvTitulo.setText("Registrar Instructor");
            }
            btnGuardar.setText("Guardar");
            tvUidInstructor.setText("UID: " + uidInstructor);
        }
    }

    private void cargarDatosInstructor() {
        String nombres = getIntent().getStringExtra("INSTRUCTOR_NOMBRES");
        String apellidos = getIntent().getStringExtra("INSTRUCTOR_APELLIDOS");
        String correo = getIntent().getStringExtra("INSTRUCTOR_CORREO");
        String dni = getIntent().getStringExtra("INSTRUCTOR_DNI");
        String telefono = getIntent().getStringExtra("INSTRUCTOR_TELEFONO");
        String direccion = getIntent().getStringExtra("INSTRUCTOR_DIRECCION");
        String especialidad = getIntent().getStringExtra("INSTRUCTOR_ESPECIALIDAD");

        if (nombres != null) etNombres.setText(nombres);
        if (apellidos != null) etApellidos.setText(apellidos);
        if (correo != null) etCorreo.setText(correo);
        if (dni != null) etDni.setText(dni);
        if (telefono != null) etTelefono.setText(telefono);
        if (direccion != null) etDireccion.setText(direccion);
        if (especialidad != null) etEspecialidad.setText(especialidad);
    }

    private void setupListeners() {
        btnGuardar.setOnClickListener(v -> {
            if (modoEdicion) {
                actualizarInstructor();
            } else {
                guardarInstructor();
            }
        });
    }

    private void guardarInstructor() {
        String nombres = etNombres.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String especialidad = etEspecialidad.getText().toString().trim();

        if (!validarCampos(nombres, apellidos, correo, dni, telefono, especialidad)) {
            return;
        }

        btnGuardar.setEnabled(false);
        btnGuardar.setText("Guardando...");

        String fechaRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Instructor instructor = new Instructor(nombres, apellidos, correo, dni, telefono, direccion, especialidad, fechaRegistro);

        databaseReference.child("usuarios")
                .child(codigoUsuario)
                .child("instructores")
                .child(uidInstructor)
                .setValue(instructor)
                .addOnCompleteListener(task -> {
                    btnGuardar.setEnabled(true);
                    btnGuardar.setText("Guardar");

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Instructor registrado exitosamente", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al registrar instructor: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void actualizarInstructor() {
        String nombres = etNombres.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String especialidad = etEspecialidad.getText().toString().trim();

        if (!validarCampos(nombres, apellidos, correo, dni, telefono, especialidad)) {
            return;
        }

        btnGuardar.setEnabled(false);
        btnGuardar.setText("Actualizando...");

        String fechaRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Instructor instructor = new Instructor(nombres, apellidos, correo, dni, telefono, direccion, especialidad, fechaRegistro);

        databaseReference.child("usuarios")
                .child(codigoUsuario)
                .child("instructores")
                .child(instructorId)
                .setValue(instructor)
                .addOnCompleteListener(task -> {
                    btnGuardar.setEnabled(true);
                    btnGuardar.setText("Actualizar");

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Instructor actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al actualizar instructor: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validarCampos(String nombres, String apellidos, String correo, String dni, String telefono, String especialidad) {
        if (TextUtils.isEmpty(nombres)) {
            etNombres.setError("Ingrese el nombre");
            etNombres.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(apellidos)) {
            etApellidos.setError("Ingrese los apellidos");
            etApellidos.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("Ingrese el correo");
            etCorreo.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Correo no válido");
            etCorreo.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(dni)) {
            etDni.setError("Ingrese el DNI");
            etDni.requestFocus();
            return false;
        }

        if (dni.length() != 8) {
            etDni.setError("El DNI debe tener 8 dígitos");
            etDni.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(telefono)) {
            etTelefono.setError("Ingrese el teléfono");
            etTelefono.requestFocus();
            return false;
        }

        if (telefono.length() != 9) {
            etTelefono.setError("El teléfono debe tener 9 dígitos");
            etTelefono.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(especialidad)) {
            etEspecialidad.setError("Ingrese la especialidad");
            etEspecialidad.requestFocus();
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        etNombres.setText("");
        etApellidos.setText("");
        etCorreo.setText("");
        etDni.setText("");
        etTelefono.setText("");
        etDireccion.setText("");
        etEspecialidad.setText("");

        if (!modoEdicion) {
            uidInstructor = databaseReference.child("usuarios").child(codigoUsuario).child("instructores").push().getKey();
            tvUidInstructor.setText("UID: " + uidInstructor);
        }
    }
}
