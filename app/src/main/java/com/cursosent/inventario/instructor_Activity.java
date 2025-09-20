package com.cursosent.inventario;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class instructor_Activity extends AppCompatActivity {

    private RecyclerView rvInstructores;
    private EditText etBuscarInstructor;
    private FloatingActionButton fabAgregarInstructor;
    private TextView tvTitulo;

    private InstructorAdapter instructorAdapter;
    private List<Instructor> listaInstructores;
    private List<Instructor> listaInstructoresFiltrada;

    private DatabaseReference databaseReference;
    private String codigoUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_instructor);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        codigoUsuario = getIntent().getStringExtra("CODIGO_USUARIO");
        databaseReference = FirebaseDatabase.getInstance().getReference();

        initViews();
        setupRecyclerView();
        setupListeners();
        cargarInstructores();
    }

    private void initViews() {
        rvInstructores = findViewById(R.id.rvInstructores);
        etBuscarInstructor = findViewById(R.id.etBuscarInstructor);
        fabAgregarInstructor = findViewById(R.id.fabAgregarInstructor);
        tvTitulo = findViewById(R.id.tvTitulo);
    }

    private void setupRecyclerView() {
        listaInstructores = new ArrayList<>();
        listaInstructoresFiltrada = new ArrayList<>();
        instructorAdapter = new InstructorAdapter(listaInstructoresFiltrada);
        instructorAdapter.setCodigoUsuario(codigoUsuario);
        rvInstructores.setLayoutManager(new LinearLayoutManager(this));
        rvInstructores.setAdapter(instructorAdapter);
    }

    private void setupListeners() {
        fabAgregarInstructor.setOnClickListener(v -> {
            Intent intent = new Intent(instructor_Activity.this, Agregar_instructor_Activity.class);
            intent.putExtra("CODIGO_USUARIO", codigoUsuario);
            startActivity(intent);
        });

        etBuscarInstructor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarInstructores(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarInstructores() {
        if (codigoUsuario == null) return;

        databaseReference.child("usuarios").child(codigoUsuario).child("instructores")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        listaInstructores.clear();

                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Instructor instructor = snapshot.getValue(Instructor.class);
                            if (instructor != null) {
                                instructor.setId(snapshot.getKey());
                                listaInstructores.add(instructor);
                            }
                        }

                        listaInstructoresFiltrada.clear();
                        listaInstructoresFiltrada.addAll(listaInstructores);
                        instructorAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {}
                });
    }

    private void filtrarInstructores(String texto) {
        listaInstructoresFiltrada.clear();

        if (texto.isEmpty()) {
            listaInstructoresFiltrada.addAll(listaInstructores);
        } else {
            String textoBusqueda = texto.toLowerCase();
            for (Instructor instructor : listaInstructores) {
                if (instructor.getNombres().toLowerCase().contains(textoBusqueda) ||
                        instructor.getApellidos().toLowerCase().contains(textoBusqueda) ||
                        instructor.getEspecialidad().toLowerCase().contains(textoBusqueda)) {
                    listaInstructoresFiltrada.add(instructor);
                }
            }
        }

        instructorAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (codigoUsuario != null) {
            cargarInstructores();
        }
    }
}
