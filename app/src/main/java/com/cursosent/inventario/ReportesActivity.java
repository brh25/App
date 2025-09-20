package com.cursosent.inventario;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportesActivity extends AppCompatActivity {

    private EditText etFechaInicio, etFechaFin, etBuscar;
    private RadioGroup rgTipoReporte;
    private RadioButton rbTodos, rbSolicitudes, rbDevoluciones;
    private MaterialButton btnGenerarReporte, btnExportarCSV;
    private RecyclerView rvReportes;
    private TextView tvEstadisticas;
    private MaterialCardView cardEstadisticas;

    private ReportesAdapter reportesAdapter;
    private DatabaseReference databaseSolicitudes, databaseDevoluciones;
    private List<Object> listaReportes;
    private List<Object> listaReportesFiltrada;

    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat sdfCompleto = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reportes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initFirebase();
        initViews();
        setupDatePickers();
        setupRecyclerView();
        setupListeners();
        cargarReportes();
    }

    private void initFirebase() {
        databaseSolicitudes = FirebaseDatabase.getInstance().getReference("solicitudes");
        databaseDevoluciones = FirebaseDatabase.getInstance().getReference("devoluciones");
    }

    private void initViews() {
        etFechaInicio = findViewById(R.id.etFechaInicio);
        etFechaFin = findViewById(R.id.etFechaFin);
        etBuscar = findViewById(R.id.etBuscar);

        rgTipoReporte = findViewById(R.id.rgTipoReporte);
        rbTodos = findViewById(R.id.rbTodos);
        rbSolicitudes = findViewById(R.id.rbSolicitudes);
        rbDevoluciones = findViewById(R.id.rbDevoluciones);

        btnGenerarReporte = findViewById(R.id.btnGenerarReporte);
        btnExportarCSV = findViewById(R.id.btnExportarCSV);
        rvReportes = findViewById(R.id.rvReportes);
        tvEstadisticas = findViewById(R.id.tvEstadisticas);
        cardEstadisticas = findViewById(R.id.cardEstadisticas);
    }

    private void setupDatePickers() {
        etFechaInicio.setOnClickListener(v -> mostrarDatePicker(etFechaInicio));
        etFechaFin.setOnClickListener(v -> mostrarDatePicker(etFechaFin));

        Calendar cal = Calendar.getInstance();
        etFechaFin.setText(sdf.format(cal.getTime()));
        cal.add(Calendar.MONTH, -1);
        etFechaInicio.setText(sdf.format(cal.getTime()));
    }

    private void setupRecyclerView() {
        listaReportes = new ArrayList<>();
        listaReportesFiltrada = new ArrayList<>();
        reportesAdapter = new ReportesAdapter(listaReportesFiltrada);
        rvReportes.setLayoutManager(new LinearLayoutManager(this));
        rvReportes.setAdapter(reportesAdapter);
    }

    private void setupListeners() {
        btnGenerarReporte.setOnClickListener(v -> filtrarReportes());
        btnExportarCSV.setOnClickListener(v -> exportarCSV());

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarPorTexto(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void mostrarDatePicker(EditText editText) {
        Calendar cal = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    cal.set(year, month, dayOfMonth);
                    editText.setText(sdf.format(cal.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void cargarReportes() {
        listaReportes.clear();

        databaseSolicitudes.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot solicitudSnapshot : dataSnapshot.getChildren()) {
                    Solicitud solicitud = solicitudSnapshot.getValue(Solicitud.class);
                    if (solicitud != null) {
                        solicitud.setId(solicitudSnapshot.getKey());
                        listaReportes.add(solicitud);
                    }
                }
                cargarDevoluciones();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ReportesActivity.this,
                        "Error al cargar solicitudes: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarDevoluciones() {
        databaseDevoluciones.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot devolucionSnapshot : dataSnapshot.getChildren()) {
                    Devolucion devolucion = devolucionSnapshot.getValue(Devolucion.class);
                    if (devolucion != null) {
                        devolucion.setId(devolucionSnapshot.getKey());
                        listaReportes.add(devolucion);
                    }
                }
                filtrarReportes();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ReportesActivity.this,
                        "Error al cargar devoluciones: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarReportes() {
        listaReportesFiltrada.clear();

        String fechaInicio = etFechaInicio.getText().toString();
        String fechaFin = etFechaFin.getText().toString();

        if (fechaInicio.isEmpty() || fechaFin.isEmpty()) {
            Toast.makeText(this, "Selecciona ambas fechas", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date dateInicio = sdf.parse(fechaInicio);
            Date dateFin = sdf.parse(fechaFin);

            Calendar cal = Calendar.getInstance();
            cal.setTime(dateFin);
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            dateFin = cal.getTime();

            int tipoSeleccionado = rgTipoReporte.getCheckedRadioButtonId();

            for (Object item : listaReportes) {
                boolean incluir = false;
                Date fechaItem = null;

                if (item instanceof Solicitud) {
                    Solicitud solicitud = (Solicitud) item;

                    if (tipoSeleccionado == R.id.rbTodos || tipoSeleccionado == R.id.rbSolicitudes) {
                        try {
                            fechaItem = sdfCompleto.parse(solicitud.getFechaSolicitud());
                        } catch (ParseException e) {
                            try {
                                fechaItem = sdf.parse(solicitud.getFechaSolicitud());
                            } catch (ParseException ex) {
                                continue;
                            }
                        }

                        if (fechaItem != null && fechaItem.after(dateInicio) && fechaItem.before(dateFin)) {
                            incluir = true;
                        }
                    }
                } else if (item instanceof Devolucion) {
                    Devolucion devolucion = (Devolucion) item;

                    if (tipoSeleccionado == R.id.rbTodos || tipoSeleccionado == R.id.rbDevoluciones) {
                        try {
                            fechaItem = sdfCompleto.parse(devolucion.getFechaDevolucion());
                        } catch (ParseException e) {
                            try {
                                fechaItem = sdf.parse(devolucion.getFechaDevolucion());
                            } catch (ParseException ex) {
                                continue;
                            }
                        }

                        if (fechaItem != null && fechaItem.after(dateInicio) && fechaItem.before(dateFin)) {
                            incluir = true;
                        }
                    }
                }

                if (incluir) {
                    listaReportesFiltrada.add(item);
                }
            }

            Collections.sort(listaReportesFiltrada, (o1, o2) -> {
                try {
                    Date fecha1 = null, fecha2 = null;

                    if (o1 instanceof Solicitud) {
                        fecha1 = sdfCompleto.parse(((Solicitud) o1).getFechaSolicitud());
                    } else if (o1 instanceof Devolucion) {
                        fecha1 = sdfCompleto.parse(((Devolucion) o1).getFechaDevolucion());
                    }

                    if (o2 instanceof Solicitud) {
                        fecha2 = sdfCompleto.parse(((Solicitud) o2).getFechaSolicitud());
                    } else if (o2 instanceof Devolucion) {
                        fecha2 = sdfCompleto.parse(((Devolucion) o2).getFechaDevolucion());
                    }

                    if (fecha1 != null && fecha2 != null) {
                        return fecha2.compareTo(fecha1);
                    }
                } catch (ParseException e) {}
                return 0;
            });

            reportesAdapter.updateReportes(listaReportesFiltrada);
            actualizarEstadisticas();

        } catch (ParseException e) {
            Toast.makeText(this, "Error en el formato de fecha", Toast.LENGTH_SHORT).show();
        }
    }

    private void filtrarPorTexto(String texto) {
        if (texto.isEmpty()) {
            reportesAdapter.updateReportes(listaReportesFiltrada);
            return;
        }

        List<Object> listaFiltrada = new ArrayList<>();
        String textoBusqueda = texto.toLowerCase().trim();

        for (Object item : listaReportesFiltrada) {
            boolean coincide = false;

            if (item instanceof Solicitud) {
                Solicitud solicitud = (Solicitud) item;
                coincide = solicitud.getNombreInstructor().toLowerCase().contains(textoBusqueda) ||
                        solicitud.getCodigoInstructor().toLowerCase().contains(textoBusqueda) ||
                        solicitud.getTipoEquipo().toLowerCase().contains(textoBusqueda) ||
                        solicitud.getMarcaEquipo().toLowerCase().contains(textoBusqueda) ||
                        solicitud.getModeloEquipo().toLowerCase().contains(textoBusqueda);
            } else if (item instanceof Devolucion) {
                Devolucion devolucion = (Devolucion) item;
                coincide = devolucion.getNombreInstructor().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getCodigoInstructor().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getTipoEquipo().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getMarcaEquipo().toLowerCase().contains(textoBusqueda) ||
                        devolucion.getModeloEquipo().toLowerCase().contains(textoBusqueda);
            }

            if (coincide) {
                listaFiltrada.add(item);
            }
        }

        reportesAdapter.updateReportes(listaFiltrada);
    }

    private void actualizarEstadisticas() {
        int totalSolicitudes = 0;
        int totalDevoluciones = 0;
        int equiposSolicitados = 0;
        int equiposDevueltos = 0;
        Map<String, Integer> tiposEquipos = new HashMap<>();

        for (Object item : listaReportesFiltrada) {
            if (item instanceof Solicitud) {
                Solicitud solicitud = (Solicitud) item;
                totalSolicitudes++;
                equiposSolicitados += solicitud.getCantidadSolicitada();

                String tipo = solicitud.getTipoEquipo();
                tiposEquipos.put(tipo, tiposEquipos.getOrDefault(tipo, 0) + solicitud.getCantidadSolicitada());
            } else if (item instanceof Devolucion) {
                Devolucion devolucion = (Devolucion) item;
                totalDevoluciones++;
                equiposDevueltos += devolucion.getCantidadDevuelta();
            }
        }

        StringBuilder estadisticas = new StringBuilder();
        estadisticas.append("📊 ESTADÍSTICAS DEL PERÍODO\n\n");
        estadisticas.append("• Total solicitudes: ").append(totalSolicitudes).append("\n");
        estadisticas.append("• Total devoluciones: ").append(totalDevoluciones).append("\n");
        estadisticas.append("• Equipos solicitados: ").append(equiposSolicitados).append("\n");
        estadisticas.append("• Equipos devueltos: ").append(equiposDevueltos).append("\n\n");

        if (!tiposEquipos.isEmpty()) {
            estadisticas.append("📱 EQUIPOS MÁS SOLICITADOS:\n");
            tiposEquipos.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .limit(5)
                    .forEach(entry -> estadisticas.append("• ")
                            .append(entry.getKey())
                            .append(": ")
                            .append(entry.getValue())
                            .append("\n"));
        }

        tvEstadisticas.setText(estadisticas.toString());
        cardEstadisticas.setVisibility(View.VISIBLE);
    }

    private void exportarCSV() {
        if (listaReportesFiltrada.isEmpty()) {
            Toast.makeText(this, "No hay datos para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String fechaActual = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String nombreArchivo = "reporte_inventario_" + fechaActual + ".csv";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, nombreArchivo);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    String header = "Tipo,Fecha,Instructor,Codigo Instructor,Email,Tipo Equipo,Marca,Modelo,Cantidad,Estado,Observaciones\n";
                    out.write(header.getBytes());

                    for (Object item : listaReportesFiltrada) {
                        StringBuilder linea = new StringBuilder();

                        if (item instanceof Solicitud) {
                            Solicitud s = (Solicitud) item;
                            linea.append("SOLICITUD,")
                                    .append(s.getFechaSolicitud()).append(",")
                                    .append(s.getNombreInstructor()).append(",")
                                    .append(s.getCodigoInstructor()).append(",")
                                    .append(s.getEmailInstructor()).append(",")
                                    .append(s.getTipoEquipo()).append(",")
                                    .append(s.getMarcaEquipo()).append(",")
                                    .append(s.getModeloEquipo()).append(",")
                                    .append(s.getCantidadSolicitada()).append(",")
                                    .append(s.getEstado()).append(",")
                                    .append("\"").append(s.getObservaciones() != null ? s.getObservaciones().replace("\"", "\"\"") : "").append("\"")
                                    .append("\n");
                        } else if (item instanceof Devolucion) {
                            Devolucion d = (Devolucion) item;
                            linea.append("DEVOLUCIÓN,")
                                    .append(d.getFechaDevolucion()).append(",")
                                    .append(d.getNombreInstructor()).append(",")
                                    .append(d.getCodigoInstructor()).append(",")
                                    .append(d.getEmailInstructor()).append(",")
                                    .append(d.getTipoEquipo()).append(",")
                                    .append(d.getMarcaEquipo()).append(",")
                                    .append(d.getModeloEquipo()).append(",")
                                    .append(d.getCantidadDevuelta()).append(",")
                                    .append("DEVUELTO").append(",")
                                    .append("\"").append(d.getObservaciones() != null ? d.getObservaciones().replace("\"", "\"\"") : "").append("\"")
                                    .append("\n");
                        }

                        out.write(linea.toString().getBytes());
                    }

                    out.flush();
                    Toast.makeText(this, "Reporte exportado en Descargas: " + nombreArchivo, Toast.LENGTH_LONG).show();
                }
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error al exportar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
