package com.cursosent.inventario;

import android.os.Bundle;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MisDevoluciones_Activity extends AppCompatActivity implements MisDevolucionesAdapter.OnDevolucionListener {

    private RecyclerView rvDevoluciones;
    private MisDevolucionesAdapter devolucionesAdapter;
    private DatabaseReference databaseSolicitudes, databaseEquipos, databaseDevoluciones;
    private List<Solicitud> listaDevoluciones;

    private String nombreInstructor;
    private String codigoInstructor;
    private String emailInstructor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_devoluciones);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes");
        databaseEquipos = FirebaseDatabase.getInstance().getReference("equipos");
        databaseDevoluciones = FirebaseDatabase.getInstance().getReference("devoluciones");

        getIntentData();
        initViews();
        setupRecyclerView();
        cargarSolicitudesAprobadas();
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
        rvDevoluciones = findViewById(R.id.rvMisDevoluciones);
    }

    private void setupRecyclerView() {
        listaDevoluciones = new ArrayList<>();
        devolucionesAdapter = new MisDevolucionesAdapter(listaDevoluciones, this);
        rvDevoluciones.setLayoutManager(new LinearLayoutManager(this));
        rvDevoluciones.setAdapter(devolucionesAdapter);
    }

    private void cargarSolicitudesAprobadas() {
        Query query = databaseSolicitudes
                .orderByChild("codigoInstructor")
                .equalTo(codigoInstructor);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                listaDevoluciones.clear();

                for (DataSnapshot solicitudSnapshot : dataSnapshot.getChildren()) {
                    Solicitud solicitud = solicitudSnapshot.getValue(Solicitud.class);
                    if (solicitud != null &&
                            "APROBADA".equals(solicitud.getEstado()) &&
                            !solicitud.isDevuelto()) {
                        solicitud.setId(solicitudSnapshot.getKey());
                        listaDevoluciones.add(solicitud);
                    }
                }

                devolucionesAdapter.updateDevoluciones(listaDevoluciones);

                if (listaDevoluciones.isEmpty()) {
                    Toast.makeText(MisDevoluciones_Activity.this,
                            "No hay equipos pendientes de devolución", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(MisDevoluciones_Activity.this,
                        "Error al cargar devoluciones: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDevolver(Solicitud solicitud, String observaciones) {
        databaseEquipos.child(solicitud.getEquipoId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Equipo equipo = dataSnapshot.getValue(Equipo.class);
                    if (equipo != null) {
                        int nuevaCantidad = equipo.getCantidad() + solicitud.getCantidadSolicitada();
                        equipo.setCantidad(nuevaCantidad);

                        databaseEquipos.child(solicitud.getEquipoId()).setValue(equipo)
                                .addOnCompleteListener(equipoTask -> {
                                    if (equipoTask.isSuccessful()) {
                                        actualizarSolicitudDevuelta(solicitud, observaciones);
                                        crearRegistroDevolucion(solicitud, observaciones);
                                    } else {
                                        Toast.makeText(MisDevoluciones_Activity.this,
                                                "Error al actualizar inventario", Toast.LENGTH_LONG).show();
                                    }
                                });
                    }
                } else {
                    Toast.makeText(MisDevoluciones_Activity.this,
                            "El equipo ya no existe en el inventario", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(MisDevoluciones_Activity.this,
                        "Error al procesar devolución: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void actualizarSolicitudDevuelta(Solicitud solicitud, String observaciones) {
        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        solicitud.setDevuelto(true);
        solicitud.setFechaDevolucion(fechaActual);
        solicitud.setObservacionesDevolucion(observaciones);

        databaseSolicitudes.child(solicitud.getId()).setValue(solicitud)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Devolución realizada correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Error al actualizar solicitud", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void crearRegistroDevolucion(Solicitud solicitud, String observaciones) {
        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String devolucionId = databaseDevoluciones.push().getKey();

        Devolucion devolucion = new Devolucion(
                devolucionId,
                solicitud.getId(),
                solicitud.getNombreInstructor(),
                solicitud.getCodigoInstructor(),
                solicitud.getEmailInstructor(),
                solicitud.getTipoEquipo(),
                solicitud.getMarcaEquipo(),
                solicitud.getModeloEquipo(),
                solicitud.getCantidadSolicitada(),
                solicitud.getFechaSolicitud(),
                fechaActual,
                observaciones,
                solicitud.getEquipoId()
        );

        if (devolucionId != null) {
            databaseDevoluciones.child(devolucionId).setValue(devolucion);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarSolicitudesAprobadas();
    }
}
