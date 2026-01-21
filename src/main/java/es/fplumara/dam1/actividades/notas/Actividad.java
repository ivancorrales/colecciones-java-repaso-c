package es.fplumara.dam1.actividades.notas;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@FunctionalInterface
interface Operacion<T> {
    void procesar(String dni, String asignatura, double nota, T map);
}

public class Actividad {


    private Map<String, Double> mediaPorDNI(List<String> registros) {
        return registros.stream()
                .map(l -> l.split(";"))
                .collect(Collectors.groupingBy(
                        // a[0] -> DNI , a[1] -> Asignatura , a[2] -> nota de asignatura
                        a -> a[0],
                        Collectors.averagingDouble(a -> Double.parseDouble(a[2]))
                ));
    }

    public void parteA_MapList(List<String> registros) {
        Map<String, Double> notaMediaAlumnos = mediaPorDNI(registros);
        // Muestra la nota media por alumno
        notaMediaAlumnos.forEach((dni, nota) -> {
            System.out.printf("\n - " + dni + " -> %.2f", nota);
        });

        // Obtiene el alumno con la mejor nota media
        notaMediaAlumnos.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .findFirst()
                .ifPresent(a -> System.out.printf("\nEl alumno con mejor media es %s con una media de %.2f\n", a.getKey(), a.getValue()));
    }


    private Map<String, Map<String, Double>> notasPorAlumnoYAsignatura(List<String> registros) {
        Map<String, Map<String, Double>> notas = new TreeMap<>();

        for (String linea : registros) {
            String[] p = linea.split(";");
            String dni = p[0];
            String asignatura = p[1];
            double nota = Double.parseDouble(p[2]);
            notas.computeIfAbsent(dni, k -> new TreeMap<>())
                    .merge(asignatura, nota, Math::max);
        }
        return notas;
    }

    public void parteB_MapMap_MaxPorAsignatura(List<String> registros) {

        // 1) DNI -> (Asignatura -> NotaMax)
        Map<String, Map<String, Double>> notas = notasPorAlumnoYAsignatura(registros);


        // 2) Medias por alumno usando SOLO las asignaturas
        Map<String, Double> mediaPorAlumno = notas.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().values().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0.0)
                ));

        // 3) Mejor alumno
        mediaPorAlumno.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.printf(
                        "Mejor alumno: %s con media %.2f%n",
                        e.getKey(), e.getValue()
                ));

        // 4) Ranking (desc)
        System.out.println("\nRanking:");
        mediaPorAlumno.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("%s -> %.2f%n", e.getKey(), e.getValue()));
    }
}


