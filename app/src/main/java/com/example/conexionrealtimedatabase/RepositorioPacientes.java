package com.example.conexionrealtimedatabase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

/** Operaciones CRUD en Firebase Realtime Database, aisladas por usuario anónimo. */
public final class RepositorioPacientes {
    private RepositorioPacientes() { }

    public interface Resultado { void terminar(boolean correcto, String mensaje); }

    public static boolean identificadorValido(String id) {
        // Evita caracteres incompatibles con las claves de Firebase y datos reales.
        return id != null && id.matches("[A-Za-z0-9_-]{3,30}");
    }

    public static DatabaseReference raiz() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            throw new IllegalStateException("No se ha iniciado sesión en Firebase");
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        return FirebaseDatabase.getInstance().getReference("usuarios").child(uid);
    }

    public static DatabaseReference pacientes() {
        return raiz().child(Constantes.PACIENTES);
    }

    public static void crear(Paciente paciente, Resultado resultado) {
        final String id = paciente.getNuhsa();
        if (!identificadorValido(id)) {
            resultado.terminar(false, "Identificador no válido");
            return;
        }
        pacientes().child(id).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                resultado.terminar(false, "Ya existe un paciente con ese identificador");
                return;
            }
            Map<String, Object> cambios = new HashMap<>();
            cambios.put(Constantes.PACIENTES + "/" + id, paciente);
            cambios.put(Constantes.GRUPOS + "/" + paciente.getGrupoSanguineo() + "/" + id, paciente);
            raiz().updateChildren(cambios)
                .addOnSuccessListener(v -> resultado.terminar(true, "Paciente registrado correctamente"))
                .addOnFailureListener(e -> resultado.terminar(false, e.getMessage()));
        }).addOnFailureListener(e -> resultado.terminar(false, e.getMessage()));
    }

    public static void actualizar(Paciente anterior, Paciente nuevo, Resultado resultado) {
        String id = anterior.getNuhsa();
        if (!identificadorValido(id) || !id.equals(nuevo.getNuhsa())) {
            resultado.terminar(false, "No puede modificarse el identificador del paciente");
            return;
        }
        Map<String, Object> cambios = new HashMap<>();
        cambios.put(Constantes.PACIENTES + "/" + id, nuevo);
        cambios.put(Constantes.GRUPOS + "/" + nuevo.getGrupoSanguineo() + "/" + id, nuevo);
        if (!anterior.getGrupoSanguineo().equals(nuevo.getGrupoSanguineo())) {
            cambios.put(Constantes.GRUPOS + "/" + anterior.getGrupoSanguineo() + "/" + id, null);
        }
        raiz().updateChildren(cambios)
            .addOnSuccessListener(v -> resultado.terminar(true, "Datos actualizados"))
            .addOnFailureListener(e -> resultado.terminar(false, e.getMessage()));
    }

    public static void eliminar(Paciente paciente, Resultado resultado) {
        String id = paciente.getNuhsa();
        Map<String, Object> cambios = new HashMap<>();
        cambios.put(Constantes.PACIENTES + "/" + id, null);
        cambios.put(Constantes.GRUPOS + "/" + paciente.getGrupoSanguineo() + "/" + id, null);
        raiz().updateChildren(cambios)
            .addOnSuccessListener(v -> resultado.terminar(true, "Paciente eliminado"))
            .addOnFailureListener(e -> resultado.terminar(false, e.getMessage()));
    }
}
