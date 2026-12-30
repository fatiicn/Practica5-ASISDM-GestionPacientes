package com.example.conexionrealtimedatabase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class NuevoActivity extends AppCompatActivity {
    private EditText id, nombre, apellidos;
    private Spinner grupo;
    private Button guardar;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo);
        id = findViewById(R.id.nuevoId);
        nombre = findViewById(R.id.nuevoNombre);
        apellidos = findViewById(R.id.nuevoApellidos);
        grupo = findViewById(R.id.nuevoGrupo);
        guardar = findViewById(R.id.btnGuardarNuevo);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, Constantes.GRUPO);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        grupo.setAdapter(adaptador);
        guardar.setOnClickListener(v -> guardar());
    }

    private void guardar() {
        String valorId = id.getText().toString().trim();
        String valorNombre = nombre.getText().toString().trim();
        String valorApellidos = apellidos.getText().toString().trim();
        if (!RepositorioPacientes.identificadorValido(valorId)) {
            id.setError("3-30 caracteres; solo letras, números, - o _"); return;
        }
        if (valorNombre.isEmpty()) { nombre.setError("Obligatorio"); return; }
        if (valorApellidos.isEmpty()) { apellidos.setError("Obligatorio"); return; }
        guardar.setEnabled(false);
        Paciente paciente = new Paciente(valorNombre, valorApellidos,
            grupo.getSelectedItem().toString(), valorId);
        RepositorioPacientes.crear(paciente, (correcto, mensaje) -> {
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
            if (correcto) finish(); else guardar.setEnabled(true);
        });
    }
}
