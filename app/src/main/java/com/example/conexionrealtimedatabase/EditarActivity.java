package com.example.conexionrealtimedatabase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditarActivity extends AppCompatActivity {
    private String id;
    private Paciente original;
    private TextView identificador, estado;
    private EditText nombre, apellidos;
    private Spinner grupo;
    private Button guardar;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);
        id = getIntent().getStringExtra(Constantes.NUHSA);
        if (!RepositorioPacientes.identificadorValido(id)) { finish(); return; }
        identificador = findViewById(R.id.editarId);
        nombre = findViewById(R.id.editarNombre);
        apellidos = findViewById(R.id.editarApellidos);
        grupo = findViewById(R.id.editarGrupo);
        estado = findViewById(R.id.editarEstado);
        guardar = findViewById(R.id.btnGuardarEdicion);
        identificador.setText(id);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, Constantes.GRUPO);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        grupo.setAdapter(adaptador);
        guardar.setEnabled(false);
        guardar.setOnClickListener(v -> guardar());
        RepositorioPacientes.pacientes().child(id).get()
            .addOnSuccessListener(snapshot -> {
                original = snapshot.getValue(Paciente.class);
                if (original == null) { estado.setText("El paciente ya no existe"); return; }
                nombre.setText(original.getNombre());
                apellidos.setText(original.getApellidos());
                for (int i = 0; i < Constantes.GRUPO.length; i++) {
                    if (Constantes.GRUPO[i].equals(original.getGrupoSanguineo())) {
                        grupo.setSelection(i); break;
                    }
                }
                estado.setText("Modifica los datos y guarda los cambios");
                guardar.setEnabled(true);
            })
            .addOnFailureListener(e -> estado.setText("Error: " + e.getMessage()));
    }

    private void guardar() {
        if (original == null) return;
        String n = nombre.getText().toString().trim();
        String a = apellidos.getText().toString().trim();
        if (n.isEmpty()) { nombre.setError("Obligatorio"); return; }
        if (a.isEmpty()) { apellidos.setError("Obligatorio"); return; }
        guardar.setEnabled(false);
        Paciente actualizado = new Paciente(n, a, grupo.getSelectedItem().toString(), id);
        RepositorioPacientes.actualizar(original, actualizado, (correcto, mensaje) -> {
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
            if (correcto) finish(); else guardar.setEnabled(true);
        });
    }
}
