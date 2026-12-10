# SIGA - Sistema Integral de Gestión Académica

Proyecto desarrollado en **Java (Swing)** con **Apache NetBeans (Java with Ant)** para el avance práctico de **Programación Estructurada (C3)**.

## Integrantes del Grupo
- **Jossue Moya**
- **Jeremy Abad**
- **Carlos Pozo**

## Estructura del Proyecto
- `src/siga/Main.java`: Punto de entrada del sistema.
- `src/siga/ui/FrmPrincipal.java`: Menú principal con barra lateral (`sidebar`), indicador visual de módulo activo y navegación entre formularios.
- `src/siga/ui/PanelEstudiantes.java`: **Formulario Interno 1** (Entidad Maestra `Estudiante` — CRUD completo y validaciones).
- `src/siga/ui/PanelCalificaciones.java`: **Formulario Interno 2** (Entidad Transaccional `Calificacion` — consume dinámicamente estudiantes por `JComboBox`, aplica reglas de negocio y actualiza tabla en tiempo real).
- `src/siga/ui/PanelDashboard.java`: **Módulo Analítico (Dashboard)** preliminar con KPIs en vivo para la fase final de Minería de Datos.
- `src/siga/dao/`: Persistencia sobre archivos planos `.csv` (`ArchivoCsvHelper`, `EstudianteDAO`, `CalificacionDAO`).
- `data/estudiantes.csv` y `data/calificaciones.csv`: Archivos de datos relacionales conectados por `estudiante_id` (FK).

## Esquema Relacional (para la Ficha Técnica)
```
estudiantes.csv (Maestro)              calificaciones.csv (Transaccional)
---------------------------            ------------------------------------
id (PK)  <------------------------+    id (PK)
cedula (UNIQUE, 10 dígitos)       +--- estudiante_id (FK -> estudiantes.id)
nombres                                asignatura
correo                                 nota_parcial (0.00 - 10.00)
edad (15 - 99)                         nota_final   (0.00 - 10.00)
carrera                                promedio     (calculado)
semestre (1 - 10)                      asistencia   (0 - 100%)
beca                                   horas_estudio (0 - 80)
                                       fecha
                                       estado (Aprobado / En Riesgo / Reprobado)
```

## Cómo ejecutar en NetBeans
1. Abrir **NetBeans** → `File` → `Open Project...`
2. Seleccionar la carpeta `SIGA_GestionAcademica`.
3. Presionar **F6** (Run Project).
