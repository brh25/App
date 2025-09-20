package com.cursosent.inventario;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SolicitarEquipo_Activity extends AppCompatActivity {

    private RecyclerView rvEquipos;
    private EditText etBuscar;
    private SolicitarEquipoAdapter equipoAdapter;
    private DatabaseReference databaseEquipos, databaseSolicitudes;
    private List<Equipo> listaEquipos;

    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_solicitar_equipo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseEquipos = FirebaseDatabase.getInstance().getReference("equipos");
        databaseSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes");

        getIntentData();
        initViews();
        setupRecyclerView();
        setupSearch();
        cargarEquipos();
    }

    private void getIntentData() {
        nombreInstructor = getIntent().getStringExtra("NOMBRE_INSTRUCTOR");
        codigoInstructor = getIntent().getStringExtra("CODIGO_INSTRUCTOR");
        emailInstructor = getIntent().getStringExtra("EMAIL_INSTRUCTOR");

        if (nombreInstructor == null) nombreInstructor = "Instructor";
        if (codigoInstructor == null) codigoInstructor = "N/A";
        if (emailInstructor == null) emailInstructor = "N/A";
    }

    private void initViews() {
        rvEquipos = findViewById(R.id.rvEquiposSolicitar);
        etBuscar = findViewById(R.id.etBuscarSolicitar);
    }

    private void setupRecyclerView() {
        listaEquipos = new ArrayList<>();
        equipoAdapter = new SolicitarEquipoAdapter(listaEquipos, this::solicitarEquipo);
        rvEquipos.setLayoutManager(new LinearLayoutManager(this));
        rvEquipos.setAdapter(equipoAdapter);
    }

    private void setupSearch() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                equipoAdapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarEquipos() {
        databaseEquipos.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                listaEquipos.clear();

                for (DataSnapshot equipoSnapshot : dataSnapshot.getChildren()) {
                    Equipo equipo = equipoSnapshot.getValue(Equipo.class);
                    if (equipo != null && equipo.getCantidad() > 0) {
                        equipo.setId(equipoSnapshot.getKey());
                        listaEquipos.add(equipo);
                    }
                }

                equipoAdapter.updateEquipos(listaEquipos);

                if (listaEquipos.isEmpty()) {
                    Toast.makeText(SolicitarEquipo_Activity.this,
                            "No hay equipos disponibles", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(SolicitarEquipo_Activity.this,
                        "Error al cargar equipos: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    public void solicitarEquipo(Equipo equipo, int cantidadSolicitada, String fechaDevolucion) {
        if (cantidadSolicitada <= 0) {
            Toast.makeText(this, "Ingrese cantidad de equipos correcta", Toast.LENGTH_LONG).show();
            return;
        }

        if (cantidadSolicitada > equipo.getCantidad()) {
            Toast.makeText(this, "No hay suficiente cantidad disponible. Disponible: " +
                    equipo.getCantidad(), Toast.LENGTH_LONG).show();
            return;
        }

        if (TextUtils.isEmpty(equipo.getTipo()) || TextUtils.isEmpty(equipo.getMarca())) {
            Toast.makeText(this, "Ingrese nombre de equipo correcto", Toast.LENGTH_LONG).show();
            return;
        }

        if (TextUtils.isEmpty(fechaDevolucion)) {
            Toast.makeText(this, "Seleccione la fecha de devolución", Toast.LENGTH_LONG).show();
            return;
        }

        String solicitudId = databaseSolicitudes.push().getKey();
        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        Solicitud solicitud = new Solicitud(
                solicitudId,
                nombreInstructor,
                codigoInstructor,
                emailInstructor,
                equipo.getTipo(),
                equipo.getMarca(),
                equipo.getModelo(),
                cantidadSolicitada,
                fechaActual,
                "PENDIENTE",
                "",
                equipo.getId(),
                false,
                fechaDevolucion,
                ""
        );

        if (solicitudId != null) {
            databaseSolicitudes.child(solicitudId).setValue(solicitud)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Solicitud enviada correctamente", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Error al enviar solicitud: " +
                                            (task.getException() != null ? task.getException().getMessage() : "Error desconocido"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }
}
