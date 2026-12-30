package com.example.conexionrealtimedatabase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;

public class BuscaActivity extends AppCompatActivity {
    private String id;
    private TextView nombre, apellidos, grupo, identificador, estado;
    private Button editar, eliminar;
    private Paciente paciente;
    private DatabaseReference referencia;
    private ValueEventListener oyente;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca);
        id = getIntent().getStringExtra(Constantes.NUHSA);
        if (!RepositorioPacientes.identificadorValido(id)) { finish(); return; }
        identificador = findViewById(R.id.detalleId);
        nombre = findViewById(R.id.detalleNombre);
        apellidos = findViewById(R.id.detalleApellidos);
        grupo = findViewById(R.id.detalleGrupo);
        estado = findViewById(R.id.detalleEstado);
        editar = findViewById(R.id.btnEditar);
        eliminar = findViewById(R.id.btnEliminar);
        identificador.setText(id);
        editar.setEnabled(false); eliminar.setEnabled(false);
        editar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarActivity.class);
            intent.putExtra(Constantes.NUHSA, id);
            startActivity(intent);
        });
        eliminar.setOnClickListener(v -> confirmarEliminacion());
        referencia = RepositorioPacientes.pacientes().child(id);
    }

    @Override protected void onStart() {
        super.onStart();
        if (referencia == null) return;
        oyente = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                paciente = snapshot.getValue(Paciente.class);
                if (paciente == null) {
                    estado.setText("Paciente no encontrado");
                    nombre.setText("—"); apellidos.setText("—"); grupo.setText("—");
                } else {
                    estado.setText("Paciente encontrado");
                    nombre.setText(paciente.getNombre());
                    apellidos.setText(paciente.getApellidos());
                    grupo.setText(paciente.getGrupoSanguineo());
                }
                editar.setEnabled(paciente != null);
                eliminar.setEnabled(paciente != null);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                estado.setText("Error al consultar: " + error.getMessage());
            }
        };
        referencia.addValueEventListener(oyente);
    }

    @Override protected void onStop() {
        if (referencia != null && oyente != null) referencia.removeEventListener(oyente);
        oyente = null;
        super.onStop();
    }

    private void confirmarEliminacion() {
        if (paciente == null) return;
        new AlertDialog.Builder(this)
            .setTitle("Eliminar paciente")
            .setMessage("¿Quieres eliminar el registro " + paciente.getNuhsa() + "? Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
            .setPositiveButton("Eliminar", (dialog, which) -> {
                eliminar.setEnabled(false);
                RepositorioPacientes.eliminar(paciente, (correcto, mensaje) -> {
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                    if (correcto) finish(); else eliminar.setEnabled(true);
                });
            }).show();
    }
}
