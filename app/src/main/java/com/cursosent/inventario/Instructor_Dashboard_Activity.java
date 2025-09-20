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

public class Instructor_Dashboard_Activity extends AppCompatActivity {

    private TextView tvNombreApellido, tvUidUsuario;
    private CardView cvConsultarEquipos, cvSolicitudes, cvDevoluciones;
    private Button btnVolverDashboard;

    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_instructor_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getIntentData();
        initViews();
        displayInstructorInfo();
        setupListeners();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        nombreInstructor = intent.getStringExtra("NOMBRE_INSTRUCTOR");
        codigoInstructor = intent.getStringExtra("CODIGO_INSTRUCTOR");
        emailInstructor = intent.getStringExtra("EMAIL_INSTRUCTOR");

        if (nombreInstructor == null) nombreInstructor = "Instructor";
        if (codigoInstructor == null) codigoInstructor = "N/A";
        if (emailInstructor == null) emailInstructor = "N/A";
    }

    private void initViews() {
        tvNombreApellido = findViewById(R.id.tvNombreApellido);
        tvUidUsuario = findViewById(R.id.tvUidUsuario);
        cvConsultarEquipos = findViewById(R.id.cvConsultarEquipos);
        cvSolicitudes = findViewById(R.id.cvsolicitudes);
        cvDevoluciones = findViewById(R.id.cvdevoluciones);
        btnVolverDashboard = findViewById(R.id.btnVolverDashboard);
    }

    private void displayInstructorInfo() {
        tvNombreApellido.setText("Instructor: " + nombreInstructor);
        tvUidUsuario.setText("ID: " + codigoInstructor);
    }

    private void setupListeners() {
        cvConsultarEquipos.setOnClickListener(v -> {
            Intent intent = new Intent(Instructor_Dashboard_Activity.this, Consulta_Activity.class);
            intent.putExtra("NOMBRE_INSTRUCTOR", nombreInstructor);
            intent.putExtra("CODIGO_INSTRUCTOR", codigoInstructor);
            intent.putExtra("MODO_INSTRUCTOR", true);
            startActivity(intent);
        });

        cvSolicitudes.setOnClickListener(v -> {
            Intent intent = new Intent(Instructor_Dashboard_Activity.this, MisSolicitudes_Activity.class);
            intent.putExtra("NOMBRE_INSTRUCTOR", nombreInstructor);
            intent.putExtra("CODIGO_INSTRUCTOR", codigoInstructor);
            intent.putExtra("EMAIL_INSTRUCTOR", emailInstructor);
            startActivity(intent);
        });

        cvDevoluciones.setOnClickListener(v -> {
            Intent intent = new Intent(Instructor_Dashboard_Activity.this, MisDevoluciones_Activity.class);
            intent.putExtra("NOMBRE_INSTRUCTOR", nombreInstructor);
            intent.putExtra("CODIGO_INSTRUCTOR", codigoInstructor);
            intent.putExtra("EMAIL_INSTRUCTOR", emailInstructor);
            startActivity(intent);
        });

        btnVolverDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(Instructor_Dashboard_Activity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
