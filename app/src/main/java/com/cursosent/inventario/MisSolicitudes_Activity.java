package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MisSolicitudes_Activity extends AppCompatActivity {

    private RecyclerView rvSolicitudes;
    private Button btnNuevaSolicitud;
    private MisSolicitudesAdapter solicitudesAdapter;
    private DatabaseReference databaseSolicitudes;
    private List<Solicitud> listaSolicitudes;

    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_solicitudes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes");

        getIntentData();
        initViews();
        setupRecyclerView();
        setupListeners();
        cargarSolicitudes();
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
        rvSolicitudes = findViewById(R.id.rvMisSolicitudes);
        btnNuevaSolicitud = findViewById(R.id.btnNuevaSolicitud);
    }

    private void setupRecyclerView() {
        listaSolicitudes = new ArrayList<>();
        solicitudesAdapter = new MisSolicitudesAdapter(listaSolicitudes);
        rvSolicitudes.setLayoutManager(new LinearLayoutManager(this));
        rvSolicitudes.setAdapter(solicitudesAdapter);
    }

    private void setupListeners() {
        btnNuevaSolicitud.setOnClickListener(v -> {
            Intent intent = new Intent(MisSolicitudes_Activity.this, SolicitarEquipo_Activity.class);
            intent.putExtra("NOMBRE_INSTRUCTOR", nombreInstructor);
            intent.putExtra("CODIGO_INSTRUCTOR", codigoInstructor);
            intent.putExtra("EMAIL_INSTRUCTOR", emailInstructor);
            startActivity(intent);
        });
    }

    private void cargarSolicitudes() {
        Query query = databaseSolicitudes.orderByChild("codigoInstructor").equalTo(codigoInstructor);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                listaSolicitudes.clear();

                for (DataSnapshot solicitudSnapshot : dataSnapshot.getChildren()) {
                    Solicitud solicitud = solicitudSnapshot.getValue(Solicitud.class);
                    if (solicitud != null) {
                        solicitud.setId(solicitudSnapshot.getKey());
                        listaSolicitudes.add(solicitud);
                    }
                }

                solicitudesAdapter.updateSolicitudes(listaSolicitudes);

                if (listaSolicitudes.isEmpty()) {
                    Toast.makeText(MisSolicitudes_Activity.this,
                            "No hay solicitudes registradas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(MisSolicitudes_Activity.this,
                        "Error al cargar solicitudes: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarSolicitudes();
    }
}
