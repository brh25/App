package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private TextInputEditText etEmail, etContraseña;
    private MaterialButton btnLogin;
    private TextView tvMensajeError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseReference = FirebaseDatabase.getInstance().getReference();

        initViews();
        setupListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etUsuario);
        etContraseña = findViewById(R.id.etContraseña);
        btnLogin = findViewById(R.id.btnLogin);
        tvMensajeError = findViewById(R.id.tvMensajeError);

        TextView tvRegister = findViewById(R.id.tv_register);
        tvRegister.setOnClickListener(v -> navigateToRegister());
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String contraseña = etContraseña.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Ingrese el email");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un email válido");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contraseña)) {
            etContraseña.setError("Ingrese la contraseña");
            etContraseña.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Iniciando sesión...");
        tvMensajeError.setVisibility(View.GONE);

        verifyLogin(email, contraseña);
    }

    private void verifyLogin(String email, String contraseña) {
        databaseReference.child("usuarios").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                boolean loginExitoso = false;
                String nombreCompleto = "";
                String codigoUsuario = "";
                boolean esSupervisor = false;
                String rolUsuario = "";

                if (task.getResult().exists()) {
                    for (DataSnapshot snapshot : task.getResult().getChildren()) {
                        String dbEmail = snapshot.child("email").getValue(String.class);
                        String dbPassword = snapshot.child("password").getValue(String.class);
                        String dbNombre = snapshot.child("nombre").getValue(String.class);
                        String dbApellido = snapshot.child("apellidos").getValue(String.class);
                        String dbRol = snapshot.child("rol").getValue(String.class);

                        if (dbEmail != null && dbPassword != null &&
                                dbEmail.equalsIgnoreCase(email) && dbPassword.equals(contraseña)) {
                            loginExitoso = true;
                            codigoUsuario = snapshot.getKey();
                            nombreCompleto = dbNombre != null ? dbNombre : "Usuario";
                            rolUsuario = dbRol != null ? dbRol : "";

                            if (dbApellido != null && !dbApellido.isEmpty()) {
                                nombreCompleto += " " + dbApellido;
                            }

                            if ("Supervisor".equalsIgnoreCase(rolUsuario)) {
                                esSupervisor = true;
                            }

                            break;
                        }
                    }
                }

                if (loginExitoso) {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Iniciar Sesión");
                    Toast.makeText(this, "Bienvenido " + nombreCompleto, Toast.LENGTH_SHORT).show();
                    navigateToConsultas(nombreCompleto, codigoUsuario, esSupervisor, email);
                } else {
                    verifyInstructorLogin(email, contraseña);
                }

            } else {
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar Sesión");
                showError("Error de conexión: " + (task.getException() != null ?
                        task.getException().getMessage() : "Error desconocido"));
            }
        });
    }

    private void verifyInstructorLogin(String email, String dni) {
        databaseReference.child("usuarios").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                boolean instructorEncontrado = false;
                String nombreInstructor = "";
                String codigoInstructor = "";

                if (task.getResult().exists()) {
                    for (DataSnapshot userSnapshot : task.getResult().getChildren()) {
                        DataSnapshot instructoresSnapshot = userSnapshot.child("instructores");

                        if (instructoresSnapshot.exists()) {
                            for (DataSnapshot instructorSnapshot : instructoresSnapshot.getChildren()) {
                                String dbEmail = instructorSnapshot.child("correo").getValue(String.class);
                                String dbDni = instructorSnapshot.child("dni").getValue(String.class);
                                String dbNombres = instructorSnapshot.child("nombres").getValue(String.class);
                                String dbApellidos = instructorSnapshot.child("apellidos").getValue(String.class);

                                if (dbEmail != null && dbDni != null &&
                                        dbEmail.equalsIgnoreCase(email) && dbDni.equals(dni)) {
                                    instructorEncontrado = true;
                                    codigoInstructor = instructorSnapshot.getKey();
                                    nombreInstructor = dbNombres != null ? dbNombres : "Instructor";

                                    if (dbApellidos != null && !dbApellidos.isEmpty()) {
                                        nombreInstructor += " " + dbApellidos;
                                    }
                                    break;
                                }
                            }

                            if (instructorEncontrado) break;
                        }
                    }
                }

                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar Sesión");

                if (instructorEncontrado) {
                    Toast.makeText(this, "Bienvenido Instructor " + nombreInstructor, Toast.LENGTH_SHORT).show();
                    navigateToInstructorDashboard(nombreInstructor, codigoInstructor, email);
                } else {
                    showError("Email o DNI incorrectos");
                }

            } else {
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar Sesión");
                showError("Error de conexión: " + (task.getException() != null ?
                        task.getException().getMessage() : "Error desconocido"));
            }
        });
    }

    private void navigateToInstructorDashboard(String nombreInstructor, String codigoInstructor, String email) {
        Intent intent = new Intent(MainActivity.this, Instructor_Dashboard_Activity.class);
        intent.putExtra("NOMBRE_INSTRUCTOR", nombreInstructor);
        intent.putExtra("CODIGO_INSTRUCTOR", codigoInstructor);
        intent.putExtra("EMAIL_INSTRUCTOR", email);
        startActivity(intent);
        finish();
    }

    private void navigateToConsultas(String nombreCompleto, String codigoUsuario, boolean esSupervisor, String email) {
        Intent intent = new Intent(MainActivity.this, ConsultasActivity.class);
        intent.putExtra("NOMBRE_USUARIO", nombreCompleto);
        intent.putExtra("CODIGO_USUARIO", codigoUsuario);
        intent.putExtra("ES_SUPERVISOR", esSupervisor);
        intent.putExtra("EMAIL_USUARIO", email);
        startActivity(intent);
        finish();
    }

    private void showError(String mensaje) {
        tvMensajeError.setText(mensaje);
        tvMensajeError.setVisibility(View.VISIBLE);
    }

    private void navigateToRegister() {
        Intent intent = new Intent(MainActivity.this, Registro_Activity.class);
        startActivity(intent);
    }
}
