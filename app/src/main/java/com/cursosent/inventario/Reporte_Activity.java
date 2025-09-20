package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Reporte_Activity extends AppCompatActivity {

    private TextInputEditText etNombre, etApellidos, etCorreo, etDispositivo, etCantidad;
    private Button btnEnviarSolicitud, btnRegresarLogin;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reporte);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseReference = FirebaseDatabase.getInstance().getReference();

        etNombre = findViewById(R.id.etNombre);
        etApellidos = findViewById(R.id.etApellidos);
        etCorreo = findViewById(R.id.etCorreo);
        etDispositivo = findViewById(R.id.etDispositivo);
        etCantidad = findViewById(R.id.etCantidad);
        btnEnviarSolicitud = findViewById(R.id.btnEnviarSolicitud);
        btnRegresarLogin = findViewById(R.id.btnRegresarLogin);

        String nombreUsuario = getIntent().getStringExtra("NOMBRE_USUARIO");
        if (nombreUsuario != null) {
            etNombre.setText(nombreUsuario);
        }

        btnEnviarSolicitud.setOnClickListener(v -> enviarSolicitud());

        btnRegresarLogin.setOnClickListener(v -> {
            Intent intent = new Intent(Reporte_Activity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void enviarSolicitud() {
        String nombre = etNombre.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String dispositivo = etDispositivo.getText().toString().trim();
        String cantidadStr = etCantidad.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("Ingrese nombre");
            etNombre.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(apellidos)) {
            etApellidos.setError("Ingrese apellidos");
            etApellidos.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("Ingrese correo");
            etCorreo.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Correo no válido");
            etCorreo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dispositivo)) {
            etDispositivo.setError("Ingrese dispositivo");
            etDispositivo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(cantidadStr)) {
            etCantidad.setError("Ingrese cantidad");
            etCantidad.requestFocus();
            return;
        }

        int cantidad = 0;
        try {
            cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                etCantidad.setError("Cantidad debe ser mayor que cero");
                etCantidad.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etCantidad.setError("Cantidad inválida");
            etCantidad.requestFocus();
            return;
        }

        Map<String, Object> solicitud = new HashMap<>();
        solicitud.put("nombre", nombre);
        solicitud.put("apellidos", apellidos);
        solicitud.put("correo", correo);
        solicitud.put("dispositivo", dispositivo);
        solicitud.put("cantidad", cantidad);

        databaseReference.child("solicitudes").push().setValue(solicitud)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Reporte_Activity.this, "Solicitud enviada con éxito", Toast.LENGTH_SHORT).show();
                    limpiarCampos();
                })
                .addOnFailureListener(e -> Toast.makeText(Reporte_Activity.this, "Error al enviar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void limpiarCampos() {
        etApellidos.setText("");
        etCorreo.setText("");
        etDispositivo.setText("");
        etCantidad.setText("");
    }
}
