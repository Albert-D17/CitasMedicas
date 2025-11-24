# SistemaCitasMedicas-Fase2
Proyecto Java (Java 11) - Fase 2 del sistema de citas médicas.

## Ejecutar
Compilar todos los .java y ejecutar Main:

```
javac -d out $(find src -name "*.java")
java -cp out com.miempresa.citasmedicas.Main
```

Usuarios de ejemplo (correo / contraseña):
- admin@clinic.com / admin (Administrador)
- recep@clinic.com / recep (Recepcionista)
- ana@ejemplo.com / paciente (Paciente)
- lucia@hospital.com / medico (Medico)

Duración estándar de cita: 30 minutos.
No hay persistencia: todos los datos en memoria.
