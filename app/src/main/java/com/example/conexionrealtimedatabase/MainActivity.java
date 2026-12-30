package com.example.conexionrealtimedatabase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private EditText campoId;
    private TextView estado;
    private Button btnGenerar, btnBuscar, btnNuevo, btnLista;
    private boolean conectado;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        campoId = findViewById(R.id.campoId);
        estado = findViewById(R.id.tvEstado);
        btnGenerar = findViewById(R.id.btnGenerar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnLista = findViewById(R.id.btnLista);
        habilitar(false);
        btnGenerar.setOnClickListener(v -> generarPaciente());
        btnBuscar.setOnClickListener(v -> {
            String id = campoId.getText().toString().trim();
            if (!RepositorioPacientes.identificadorValido(id)) {
                campoId.setError("Escribe un identificador de 3 a 30 caracteres (letras, números, - o _)");
                return;
            }
            Intent intent = new Intent(this, BuscaActivity.class);
            intent.putExtra(Constantes.NUHSA, id);
            startActivity(intent);
        });
        btnNuevo.setOnClickListener(v -> startActivity(new Intent(this, NuevoActivity.class)));
        btnLista.setOnClickListener(v -> startActivity(new Intent(this, ListaActivity.class)));
        conectarFirebase();
    }

    private void habilitar(boolean habilitado) {
        conectado = habilitado;
        btnGenerar.setEnabled(habilitado);
        btnBuscar.setEnabled(habilitado);
        btnNuevo.setEnabled(habilitado);
        btnLista.setEnabled(habilitado);
    }

    private void conectarFirebase() {
        estado.setText("Conectando con Firebase...");
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            habilitar(true);
            estado.setText("Conectado · base de datos de pruebas");
            return;
        }
        FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener(tarea -> {
            if (tarea.isSuccessful()) {
                habilitar(true);
                estado.setText("Conectado · base de datos de pruebas");
            } else {
                habilitar(false);
                estado.setText("No se pudo autenticar en Firebase. Revisa la configuración y vuelve a abrir la app.");
                Toast.makeText(this, "Error de Firebase: " + (tarea.getException() == null ? "desconocido" : tarea.getException().getMessage()), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void generarPaciente() {
        if (!conectado) return;
        Random r = new Random();
        String id = Constantes.NUHSA + (10000 + r.nextInt(90000));
        Paciente p = new Paciente(
            Constantes.NOMBRES[r.nextInt(Constantes.NOMBRES.length)],
            Constantes.APELLIDOS[r.nextInt(Constantes.APELLIDOS.length)] + " " + Constantes.APELLIDOS[r.nextInt(Constantes.APELLIDOS.length)],
            Constantes.GRUPO[r.nextInt(Constantes.GRUPO.length)], id);
        btnGenerar.setEnabled(false);
        RepositorioPacientes.crear(p, (correcto, mensaje) -> {
            btnGenerar.setEnabled(true);
            estado.setText(mensaje + (correcto ? " · " + id : ""));
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
            if (correcto) campoId.setText(id);
        });
    }
}
