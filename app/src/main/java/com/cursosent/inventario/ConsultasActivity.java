package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ConsultasActivity extends AppCompatActivity {

    private TextView tvNombreApellido, tvUidUsuario;
    private CardView cvConsultarEquipos, cvAgregarEquipo, cvinstructores, cvreportes, cvdevoluciones, cvsolicitudes;
    private Button btnVolverDashboard;

    private String nombreUsuario;
    private String codigoUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_consultas);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getIntentData();
        initViews();
        displayUserInfo();
        setupListeners();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        nombreUsuario = intent.getStringExtra("NOMBRE_USUARIO");
        codigoUsuario = intent.getStringExtra("CODIGO_USUARIO");
        if (nombreUsuario == null) nombreUsuario = "Administrador";
        if (codigoUsuario == null) codigoUsuario = "ADMIN";
    }

    private void initViews() {
        tvNombreApellido = findViewById(R.id.tvNombreApellido);
        tvUidUsuario = findViewById(R.id.tvUidUsuario);
        cvConsultarEquipos = findViewById(R.id.cvConsultarEquipos);
        cvAgregarEquipo = findViewById(R.id.cvAgregarEquipo);
        cvinstructores = findViewById(R.id.cvinstructores);
        cvreportes = findViewById(R.id.cvreportes);
        cvdevoluciones = findViewById(R.id.cvdevoluciones);
        cvsolicitudes = findViewById(R.id.cvsolicitudes);
        btnVolverDashboard = findViewById(R.id.btnVolverDashboard);
    }

    private void displayUserInfo() {
        tvNombreApellido.setText("Usuario Nombre: " + nombreUsuario);
        tvUidUsuario.setText("Código Usuario: " + codigoUsuario);
    }

    private void setupListeners() {
        cvConsultarEquipos.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, Consulta_Activity.class);
            intent.putExtra("CODIGO_INSTRUCTOR", codigoUsuario);
            intent.putExtra("MODO_INSTRUCTOR", false);
            startActivity(intent);
        });

        cvAgregarEquipo.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, Agregar_EquipoActivity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            startActivity(intent);
        });

        cvinstructores.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, instructor_Activity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            startActivity(intent);
        });

        cvreportes.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, ReportesActivity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            intent.putExtra("NOMBRE_USUARIO", nombreUsuario);
            startActivity(intent);
        });

        cvdevoluciones.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, DevolucionesAdmin_Activity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            startActivity(intent);
        });

        cvsolicitudes.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, Solicitudes_Activity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            startActivity(intent);
        });

        btnVolverDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(ConsultasActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
