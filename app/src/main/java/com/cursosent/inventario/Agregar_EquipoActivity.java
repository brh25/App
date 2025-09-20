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

public class Agregar_EquipoActivity extends AppCompatActivity {

    private EditText etTipo, etMarca, etModelo, etEstado, etUbicacion, etCantidad;
    private Button btnGuardarEquipo;
    private TextView tvTitulo;
    private DatabaseReference databaseEquipos;
    private String codigoUsuario;
    private boolean modoEdicion = false;
    private String equipoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar_equipo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseEquipos = FirebaseDatabase.getInstance().getReference("equipos");

        getIntentData();
        initViews();
        setupUI();
        setupListeners();
    }

    private void getIntentData() {
        codigoUsuario = getIntent().getStringExtra("CODIGO_USUARIO");
        modoEdicion = getIntent().getBooleanExtra("MODO_EDICION", false);

        if (modoEdicion) {
            equipoId = getIntent().getStringExtra("EQUIPO_ID");
        }
    }

    private void initViews() {
        etTipo = findViewById(R.id.etTipo);
        etMarca = findViewById(R.id.etMarca);
        etModelo = findViewById(R.id.etModelo);
        etEstado = findViewById(R.id.etEstado);
        etUbicacion = findViewById(R.id.etUbicacion);
        etCantidad = findViewById(R.id.etCantidad);
        btnGuardarEquipo = findViewById(R.id.btnGuardarEquipo);

        try {
            tvTitulo = findViewById(R.id.tv_titulo);
        } catch (Exception e) {
            tvTitulo = null;
        }
    }

    private void setupUI() {
        if (modoEdicion) {
            if (tvTitulo != null) {
                tvTitulo.setText("Editar Equipo");
            }
            btnGuardarEquipo.setText("Actualizar");
            cargarDatosEquipo();
        } else {
            if (tvTitulo != null) {
                tvTitulo.setText("Registrar Equipo");
            }
            btnGuardarEquipo.setText("Guardar");
        }
    }

    private void cargarDatosEquipo() {
        String tipo = getIntent().getStringExtra("EQUIPO_TIPO");
        String marca = getIntent().getStringExtra("EQUIPO_MARCA");
        String modelo = getIntent().getStringExtra("EQUIPO_MODELO");
        String estado = getIntent().getStringExtra("EQUIPO_ESTADO");
        String ubicacion = getIntent().getStringExtra("EQUIPO_UBICACION");
        int cantidad = getIntent().getIntExtra("EQUIPO_CANTIDAD", 1);

        if (tipo != null) etTipo.setText(tipo);
        if (marca != null) etMarca.setText(marca);
        if (modelo != null) etModelo.setText(modelo);
        if (estado != null) etEstado.setText(estado);
        if (ubicacion != null) etUbicacion.setText(ubicacion);
        etCantidad.setText(String.valueOf(cantidad));
    }

    private void setupListeners() {
        btnGuardarEquipo.setOnClickListener(v -> {
            if (modoEdicion) {
                actualizarEquipo();
            } else {
                guardarEquipo();
            }
        });
    }

    private void guardarEquipo() {
        String tipo = etTipo.getText().toString().trim();
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        String estado = etEstado.getText().toString().trim();
        String ubicacion = etUbicacion.getText().toString().trim();
        String cantidadStr = etCantidad.getText().toString().trim();

        if (!validarCampos(tipo, marca, modelo, estado, ubicacion, cantidadStr)) {
            return;
        }

        int cantidad = Integer.parseInt(cantidadStr);
        btnGuardarEquipo.setEnabled(false);
        btnGuardarEquipo.setText("Guardando...");

        String fechaRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String nuevoEquipoId = databaseEquipos.push().getKey();

        Equipo equipo = new Equipo(nuevoEquipoId, tipo, marca, modelo, estado, ubicacion,
                cantidad, fechaRegistro, codigoUsuario);

        if (nuevoEquipoId != null) {
            databaseEquipos.child(nuevoEquipoId).setValue(equipo)
                    .addOnCompleteListener(task -> {
                        btnGuardarEquipo.setEnabled(true);
                        btnGuardarEquipo.setText("Guardar");

                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Equipo guardado exitosamente", Toast.LENGTH_SHORT).show();
                            limpiarCampos();
                            finish();
                        } else {
                            Toast.makeText(this, "Error al guardar el equipo: " +
                                            (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }

    private void actualizarEquipo() {
        String tipo = etTipo.getText().toString().trim();
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        String estado = etEstado.getText().toString().trim();
        String ubicacion = etUbicacion.getText().toString().trim();
        String cantidadStr = etCantidad.getText().toString().trim();

        if (!validarCampos(tipo, marca, modelo, estado, ubicacion, cantidadStr)) {
            return;
        }

        int cantidad = Integer.parseInt(cantidadStr);
        btnGuardarEquipo.setEnabled(false);
        btnGuardarEquipo.setText("Actualizando...");

        String fechaRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Equipo equipo = new Equipo(equipoId, tipo, marca, modelo, estado, ubicacion,
                cantidad, fechaRegistro, codigoUsuario);

        databaseEquipos.child(equipoId).setValue(equipo)
                .addOnCompleteListener(task -> {
                    btnGuardarEquipo.setEnabled(true);
                    btnGuardarEquipo.setText("Actualizar");

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Equipo actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al actualizar equipo: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validarCampos(String tipo, String marca, String modelo, String estado, String ubicacion, String cantidadStr) {
        if (TextUtils.isEmpty(tipo)) {
            etTipo.setError("El tipo es obligatorio");
            etTipo.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(marca)) {
            etMarca.setError("La marca es obligatoria");
            etMarca.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(modelo)) {
            etModelo.setError("El modelo es obligatorio");
            etModelo.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(estado)) {
            etEstado.setError("El estado es obligatorio");
            etEstado.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(ubicacion)) {
            etUbicacion.setError("La ubicación es obligatoria");
            etUbicacion.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(cantidadStr)) {
            etCantidad.setError("La cantidad es obligatoria");
            etCantidad.requestFocus();
            return false;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                etCantidad.setError("La cantidad debe ser mayor a 0");
                etCantidad.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etCantidad.setError("Ingrese una cantidad válida");
            etCantidad.requestFocus();
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        etTipo.setText("");
        etMarca.setText("");
        etModelo.setText("");
        etEstado.setText("");
        etUbicacion.setText("");
        etCantidad.setText("");
    }
}
