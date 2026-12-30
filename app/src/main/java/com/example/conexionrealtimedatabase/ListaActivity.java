package com.example.conexionrealtimedatabase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ListaActivity extends AppCompatActivity {
    private LinearLayout contenido;
    private TextView resumen;
    private DatabaseReference referencia;
    private ValueEventListener oyente;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);
        contenido = findViewById(R.id.contenidoLista);
        resumen = findViewById(R.id.listaResumen);
        referencia = RepositorioPacientes.pacientes();
    }

    @Override protected void onStart() {
        super.onStart();
        oyente = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Paciente> pacientes = new ArrayList<>();
                for (DataSnapshot item : snapshot.getChildren()) {
                    Paciente p = item.getValue(Paciente.class);
                    if (p != null && RepositorioPacientes.identificadorValido(p.getNuhsa())) pacientes.add(p);
                }
                pacientes.sort(Comparator.comparing(p -> p.getNombre() == null ? "" : p.getNombre(), String.CASE_INSENSITIVE_ORDER));
                contenido.removeAllViews();
                resumen.setText(pacientes.size() + " pacientes registrados (datos de prueba)");
                if (pacientes.isEmpty()) {
                    TextView vacio = new TextView(ListaActivity.this);
                    vacio.setText("Todavía no hay pacientes registrados.");
                    vacio.setTextSize(16);
                    contenido.addView(vacio);
                    return;
                }
                for (Paciente p : pacientes) {
                    Button b = new Button(ListaActivity.this);
                    b.setAllCaps(false);

                    b.setText(p.getNombre() + " " + p.getApellidos() + "\n" + p.getNuhsa() + " - " + p.getGrupoSanguineo());

                    b.setOnClickListener(v -> {
                        Intent intent = new Intent(ListaActivity.this, BuscaActivity.class);
                        intent.putExtra(Constantes.NUHSA, p.getNuhsa());
                        startActivity(intent);
                    });
                    contenido.addView(b);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                resumen.setText("Error al recuperar la lista: " + error.getMessage());
            }
        };
        referencia.addValueEventListener(oyente);
    }
    @Override protected void onStop() {
        if (oyente != null) referencia.removeEventListener(oyente);
        oyente = null;
        super.onStop();
    }
}
