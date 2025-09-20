package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Registro_Activity extends AppCompatActivity {

    private TextInputEditText etFullName, etUsername, etEmail, etPassword, etConfirmPassword;
    private AutoCompleteTextView spinnerRole;
    private TextInputLayout tilFullName, tilUsername, tilEmail, tilPassword, tilConfirmPassword, tilRole;
    private MaterialButton btnRegister;
    private TextView tvMessage;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseReference = FirebaseDatabase.getInstance().getReference("usuarios");

        initViews();
        setupRoleSpinner();
        setupListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.et_full_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        spinnerRole = findViewById(R.id.spinner_role);

        tilFullName = findViewById(R.id.til_full_name);
        tilUsername = findViewById(R.id.til_username);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        tilRole = findViewById(R.id.til_role);

        btnRegister = findViewById(R.id.btn_register);
        tvMessage = findViewById(R.id.tv_message);
    }

    private void setupRoleSpinner() {
        String[] roles = {"Administrador", "Supervisor"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, roles);
        spinnerRole.setAdapter(adapter);
        spinnerRole.setText("Administrador", false);
    }

    private void setupListeners() {
        TextView tvLogin = findViewById(R.id.tv_login);
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(Registro_Activity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        clearErrors();

        String fullName = etFullName.getText().toString().trim();
        String lastName = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String role = spinnerRole.getText().toString().trim();

        if (!validateInputs(fullName, lastName, email, password, confirmPassword, role)) {
            return;
        }

        showMessage("Registrando usuario...", false);
        btnRegister.setEnabled(false);

        String userId = databaseReference.push().getKey();

        Map<String, Object> usuario = new HashMap<>();
        usuario.put("nombre", fullName);
        usuario.put("apellidos", lastName);
        usuario.put("email", email);
        usuario.put("password", password);
        usuario.put("rol", role);
        usuario.put("fechaRegistro", System.currentTimeMillis());
        usuario.put("activo", true);

        if (userId != null) {
            databaseReference.child(userId).setValue(usuario)
                    .addOnCompleteListener(task -> {
                        btnRegister.setEnabled(true);
                        if (task.isSuccessful()) {
                            showMessage("¡Usuario registrado exitosamente!", true);
                            clearFields();
                            new android.os.Handler().postDelayed(() -> {
                                Intent intent = new Intent(Registro_Activity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            }, 2000);
                        } else {
                            showMessage("Error al registrar usuario: " +
                                            (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                    false);
                        }
                    })
                    .addOnFailureListener(e -> {
                        btnRegister.setEnabled(true);
                        showMessage("Error de conexión: " + e.getMessage(), false);
                    });
        }
    }

    private boolean validateInputs(String fullName, String lastName, String email, String password, String confirmPassword, String role) {
        boolean isValid = true;

        if (TextUtils.isEmpty(fullName)) {
            tilFullName.setError("El nombre es obligatorio");
            isValid = false;
        } else if (fullName.length() < 2) {
            tilFullName.setError("El nombre debe tener al menos 2 caracteres");
            isValid = false;
        }

        if (TextUtils.isEmpty(lastName)) {
            tilUsername.setError("Los apellidos son obligatorios");
            isValid = false;
        } else if (lastName.length() < 2) {
            tilUsername.setError("Los apellidos deben tener al menos 2 caracteres");
            isValid = false;
        }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("El email es obligatorio");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email no válido");
            isValid = false;
        }

        if (TextUtils.isEmpty(role)) {
            tilRole.setError("Debe seleccionar un rol");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("La contraseña es obligatoria");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("La contraseña debe tener al menos 6 caracteres");
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Confirma tu contraseña");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Las contraseñas no coinciden");
            isValid = false;
        }

        return isValid;
    }

    private void clearErrors() {
        tilFullName.setError(null);
        tilUsername.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        tilRole.setError(null);
    }

    private void clearFields() {
        etFullName.setText("");
        etUsername.setText("");
        etEmail.setText("");
        etPassword.setText("");
        etConfirmPassword.setText("");
        spinnerRole.setText("Administrador", false);
    }

    private void showMessage(String message, boolean isSuccess) {
        tvMessage.setVisibility(View.VISIBLE);
        tvMessage.setText(message);
        tvMessage.setTextColor(isSuccess ?
                getResources().getColor(android.R.color.holo_green_dark) :
                getResources().getColor(android.R.color.holo_red_dark));

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
