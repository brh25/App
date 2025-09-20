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

public class DevolucionesAdmin_Activity extends AppCompatActivity {

    private RecyclerView rvDevoluciones;
    private EditText etBuscar;
    private DevolucionesAdminAdapter devolucionesAdapter;
    private DatabaseReference databaseDevoluciones;
    private List<Devolucion> listaDevoluciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_devoluciones_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseDevoluciones = FirebaseDatabase.getInstance().getReference("devoluciones");

        initViews();
        setupRecyclerView();
        setupSearch();
        cargarDevoluciones();
    }

    private void initViews() {
        rvDevoluciones = findViewById(R.id.rvDevolucionesAdmin);
        etBuscar = findViewById(R.id.etBuscarDevoluciones);
    }

    private void setupRecyclerView() {
        listaDevoluciones = new ArrayList<>();
        devolucionesAdapter = new DevolucionesAdminAdapter(listaDevoluciones);
        rvDevoluciones.setLayoutManager(new LinearLayoutManager(this));
        rvDevoluciones.setAdapter(devolucionesAdapter);
    }

    private void setupSearch() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                devolucionesAdapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarDevoluciones() {
        databaseDevoluciones.orderByChild("fechaDevolucion")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        listaDevoluciones.clear();

                        for (DataSnapshot devolucionSnapshot : dataSnapshot.getChildren()) {
                            Devolucion devolucion = devolucionSnapshot.getValue(Devolucion.class);
                            if (devolucion != null) {
                                devolucion.setId(devolucionSnapshot.getKey());
                                listaDevoluciones.add(devolucion);
                            }
                        }

                        listaDevoluciones.sort((d1, d2) ->
                                d2.getFechaDevolucion().compareTo(d1.getFechaDevolucion()));

                        devolucionesAdapter.updateDevoluciones(listaDevoluciones);

                        if (listaDevoluciones.isEmpty()) {
                            Toast.makeText(DevolucionesAdmin_Activity.this,
                                    "No hay devoluciones registradas", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(DevolucionesAdmin_Activity.this,
                                "Error al cargar devoluciones: " + databaseError.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDevoluciones();
    }
}
