package service;

import model.Temperatura;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ProcesadorTemperaturas {

    public Map<String, Double> promediosPorCiudad(
            List<Temperatura> datos,
            LocalDate desde,
            LocalDate hasta) {
        return datos.stream()
            .filter(t -> !t.fecha().isBefore(desde) && !t.fecha().isAfter(hasta))
            .collect(Collectors.groupingBy(
                Temperatura::ciudad,
                Collectors.averagingDouble(Temperatura::temperatura)
            ));
    }

    public Optional<Temperatura> ciudadMasCalurosa(
            List<Temperatura> datos, 
            LocalDate fecha) {
        return datos.stream()
            .filter(t -> t.fecha().equals(fecha))
            .max(Comparator.comparingDouble(Temperatura::temperatura));
    }

    public Optional<Temperatura> ciudadMenosCalurosa(
            List<Temperatura> datos, 
            LocalDate fecha) {
        return datos.stream()
            .filter(t -> t.fecha().equals(fecha))
            .min(Comparator.comparingDouble(Temperatura::temperatura));
    }

    public List<Temperatura> datosFiltrados(
            List<Temperatura> datos,
            LocalDate desde,
            LocalDate hasta) {
        return datos.stream()
            .filter(t -> !t.fecha().isBefore(desde) && !t.fecha().isAfter(hasta))
            .sorted(Comparator.comparing(Temperatura::fecha)
                .thenComparing(Temperatura::ciudad))
            .toList();
    }

    public Map<String, Double> estadisticasRango(
            List<Temperatura> datos,
            LocalDate desde,
            LocalDate hasta) {
        var filtrados = datos.stream()
            .filter(t -> !t.fecha().isBefore(desde) && !t.fecha().isAfter(hasta))
            .collect(Collectors.toList());

        return Map.of(
            "minima", filtrados.stream()
                .mapToDouble(Temperatura::temperatura).min().orElse(0.0),
            "maxima", filtrados.stream()
                .mapToDouble(Temperatura::temperatura).max().orElse(0.0),
            "promedio", filtrados.stream()
                .mapToDouble(Temperatura::temperatura).average().orElse(0.0)
        );
    }
}
