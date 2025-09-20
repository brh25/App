package com.cursosent.inventario;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import java.util.ArrayList;
import java.util.List;

public class Consulta_Activity extends AppCompatActivity {

    private RecyclerView rvEquipos;
    private EditText etBuscar;
    private EquipoAdapter equipoAdapter;
    private DatabaseReference databaseEquipos;
    private List<Equipo> listaEquipos;
    private String codigoUsuario;
    private boolean modoInstructor = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_consulta);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseEquipos = FirebaseDatabase.getInstance().getReference("equipos");
        codigoUsuario = getIntent().getStringExtra("CODIGO_INSTRUCTOR");
        modoInstructor = getIntent().getBooleanExtra("MODO_INSTRUCTOR", false);

        initViews();
        setupRecyclerView();
        setupSearch();
        cargarEquipos();
    }

    private void initViews() {
        rvEquipos = findViewById(R.id.rvEquipos);
        etBuscar = findViewById(R.id.etBuscar);
    }

    private void setupRecyclerView() {
        listaEquipos = new ArrayList<>();
        equipoAdapter = new EquipoAdapter(listaEquipos);
        equipoAdapter.setCodigoUsuario(codigoUsuario);
        equipoAdapter.setModoInstructor(modoInstructor);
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
                    if (equipo != null) {
                        equipo.setId(equipoSnapshot.getKey());
                        listaEquipos.add(equipo);
                    }
                }
                equipoAdapter.updateEquipos(listaEquipos);
                if (listaEquipos.isEmpty()) {
                    Toast.makeText(Consulta_Activity.this,
                            "No hay equipos registrados", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Consulta_Activity.this,
                        "Error al cargar equipos: " + databaseError.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEquipos();
    }
}
