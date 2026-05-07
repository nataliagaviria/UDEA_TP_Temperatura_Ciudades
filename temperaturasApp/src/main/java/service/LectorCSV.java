package service;

import model.Temperatura;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LectorCSV {
    public static List<Temperatura> leerTemperaturas(Path archivo) throws IOException {
        return Files.lines(archivo, Charset.forName("Windows-1252"))
            .skip(1) // saltar header
            .map(String::trim)
            .filter(linea -> !linea.isEmpty())
            .map(Temperatura::fromCsv)   // puede retornar null
            .filter(t -> t != null)     // eliminar los null
            .toList();
    }
}