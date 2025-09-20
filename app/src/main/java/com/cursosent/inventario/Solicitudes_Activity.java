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
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Solicitudes_Activity extends AppCompatActivity implements SolicitudesAdapter.OnSolicitudActionListener {

    private RecyclerView rvSolicitudes;
    private SolicitudesAdapter solicitudesAdapter;
    private DatabaseReference databaseSolicitudes, databaseEquipos;
    private List<Solicitud> listaSolicitudes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_solicitudes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes");
        databaseEquipos = FirebaseDatabase.getInstance().getReference("equipos");

        initViews();
        setupRecyclerView();
        cargarSolicitudes();
    }

    private void initViews() {
        rvSolicitudes = findViewById(R.id.rvSolicitudesAdmin);
    }

    private void setupRecyclerView() {
        listaSolicitudes = new ArrayList<>();
        solicitudesAdapter = new SolicitudesAdapter(listaSolicitudes, this);
        rvSolicitudes.setLayoutManager(new LinearLayoutManager(this));
        rvSolicitudes.setAdapter(solicitudesAdapter);
    }

    private void cargarSolicitudes() {
        databaseSolicitudes.addValueEventListener(new ValueEventListener() {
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
                    Toast.makeText(Solicitudes_Activity.this,
                            "No hay solicitudes registradas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Solicitudes_Activity.this,
                        "Error al cargar solicitudes: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onAprobarSolicitud(Solicitud solicitud, String observaciones) {
        verificarDisponibilidadYAprobar(solicitud, observaciones);
    }

    @Override
    public void onRechazarSolicitud(Solicitud solicitud, String motivo) {
        solicitud.setEstado("RECHAZADA");
        solicitud.setObservaciones(motivo);

        databaseSolicitudes.child(solicitud.getId()).setValue(solicitud)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Solicitud rechazada", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Error al rechazar solicitud", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void verificarDisponibilidadYAprobar(Solicitud solicitud, String observaciones) {
        databaseEquipos.child(solicitud.getEquipoId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Equipo equipo = dataSnapshot.getValue(Equipo.class);
                    if (equipo != null) {
                        int cantidadDisponible = equipo.getCantidad();
                        int cantidadSolicitada = solicitud.getCantidadSolicitada();

                        if (cantidadDisponible >= cantidadSolicitada) {
                            aprobarSolicitudYActualizarInventario(solicitud, equipo, observaciones);
                        } else {
                            Toast.makeText(Solicitudes_Activity.this,
                                    "No hay suficiente cantidad disponible. Disponible: " + cantidadDisponible +
                                            ", Solicitado: " + cantidadSolicitada, Toast.LENGTH_LONG).show();
                        }
                    }
                } else {
                    Toast.makeText(Solicitudes_Activity.this,
                            "El equipo solicitado ya no existe", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Solicitudes_Activity.this,
                        "Error al verificar disponibilidad: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void aprobarSolicitudYActualizarInventario(Solicitud solicitud, Equipo equipo, String observaciones) {
        int nuevaCantidad = equipo.getCantidad() - solicitud.getCantidadSolicitada();
        equipo.setCantidad(nuevaCantidad);

        solicitud.setEstado("APROBADA");
        solicitud.setObservaciones(observaciones);

        databaseEquipos.child(solicitud.getEquipoId()).setValue(equipo)
                .addOnCompleteListener(equipoTask -> {
                    if (equipoTask.isSuccessful()) {
                        databaseSolicitudes.child(solicitud.getId()).setValue(solicitud)
                                .addOnCompleteListener(solicitudTask -> {
                                    if (solicitudTask.isSuccessful()) {
                                        Toast.makeText(this, "Solicitud aprobada correctamente", Toast.LENGTH_SHORT).show();
                                    } else {
                                        equipo.setCantidad(equipo.getCantidad() + solicitud.getCantidadSolicitada());
                                        databaseEquipos.child(solicitud.getEquipoId()).setValue(equipo);
                                        Toast.makeText(this, "Error al aprobar solicitud", Toast.LENGTH_LONG).show();
                                    }
                                });
                    } else {
                        Toast.makeText(this, "Error al actualizar inventario", Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarSolicitudes();
    }
}
