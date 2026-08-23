package com.juicios.evaluativos.importer;

import com.juicios.evaluativos.dto.ErrorImportacion;
import com.juicios.evaluativos.dto.ResultadoImportacion;
import com.juicios.evaluativos.dto.TipoImportacion;
import com.juicios.evaluativos.entity.*;
import com.juicios.evaluativos.repository.AprendizRepository;
import com.juicios.evaluativos.repository.CompetenciaRepository;
import com.juicios.evaluativos.repository.FichaRepository;
import com.juicios.evaluativos.repository.ImportacionRepository;
import com.juicios.evaluativos.repository.JuicioEvaluativoRepository;
import com.juicios.evaluativos.repository.ProgramaRepository;
import com.juicios.evaluativos.repository.ResultadoAprendizajeRepository;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.text.Normalizer;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImportValidationService {
    private final AprendizRepository aprendizRepository;
    private final JuicioEvaluativoRepository juicioRepository;
    private final ResultadoAprendizajeRepository resultadoRepository;
    private final ProgramaRepository programaRepository;
    private final FichaRepository fichaRepository;
    private final CompetenciaRepository competenciaRepository;
    private final ImportacionRepository importacionRepository;

    public ImportValidationService(AprendizRepository aprendizRepository,
                                   JuicioEvaluativoRepository juicioRepository,
                                   ResultadoAprendizajeRepository resultadoRepository,
                                   ProgramaRepository programaRepository,
                                   FichaRepository fichaRepository,
                                   CompetenciaRepository competenciaRepository,
                                   ImportacionRepository importacionRepository) {
        this.aprendizRepository = aprendizRepository;
        this.juicioRepository = juicioRepository;
        this.resultadoRepository = resultadoRepository;
        this.programaRepository = programaRepository;
        this.fichaRepository = fichaRepository;
        this.competenciaRepository = competenciaRepository;
        this.importacionRepository = importacionRepository;
    }

    @Transactional
    public ResultadoImportacion importar(MultipartFile archivo, TipoImportacion tipo) {
        if (tipo != TipoImportacion.JUICIOS) {
            return new ResultadoImportacion(tipo, 0, 0, 0,
                    List.of(new ErrorImportacion(0, "tipo", "Este archivo corresponde a juicios evaluativos.")));
        }

        List<ErrorImportacion> errores = new ArrayList<>();
        int total = 0;
        int validas = 0;
        try (InputStream input = archivo.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheetAt(0);
            int headerRowIndex = findHeaderRow(sheet);
            if (headerRowIndex < 0) {
                errores.add(new ErrorImportacion(1, "encabezados", "No se encontraron los encabezados del reporte."));
                return new ResultadoImportacion(tipo, 0, 0, 0, errores);
            }

            Map<String, Integer> headers = headers(sheet.getRow(headerRowIndex));
            String programaCodigo = metadata(sheet, "codigo");
            String programaNombre = metadata(sheet, "denominacion");
            String fichaNumero = metadata(sheet, "fichadecaracterizacion");
            Programa programa = programaRepository.findByCodigo(programaCodigo)
                    .orElseGet(() -> programaRepository.save(new Programa(programaCodigo, programaNombre)));
            Ficha ficha = fichaRepository.findByNumero(fichaNumero)
                    .orElseGet(() -> fichaRepository.save(new Ficha(fichaNumero, programa)));
            Importacion importacion = importacionRepository.save(new Importacion(archivo.getOriginalFilename()));

            for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (isBlank(row)) continue;
                total++;
                int before = errores.size();
                String documento = value(row, headers.get("documento"));
                String nombres = value(row, headers.get("nombres"));
                String apellidos = value(row, headers.get("apellidos"));
                String estadoAprendiz = value(row, headers.get("estadoAprendiz"));
                String competenciaText = value(row, headers.get("competencia"));
                String resultadoText = value(row, headers.get("resultado"));
                String estadoText = value(row, headers.get("estado"));
                String funcionario = optionalValue(row, headers.get("funcionario"));
                if (documento.isBlank()) errores.add(new ErrorImportacion(i + 1, "documento", "El documento es obligatorio."));
                if (competenciaText.isBlank()) errores.add(new ErrorImportacion(i + 1, "competencia", "La competencia es obligatoria."));
                if (resultadoText.isBlank()) errores.add(new ErrorImportacion(i + 1, "resultado", "El resultado es obligatorio."));
                String state = normalizeState(estadoText);
                if (!Set.of("APROBADO", "PENDIENTE").contains(state)) errores.add(new ErrorImportacion(i + 1, "estado", "El juicio debe ser APROBADO o POR EVALUAR."));
                if (errores.size() != before) continue;

                Aprendiz aprendiz = aprendizRepository.findByDocumento(documento)
                        .orElseGet(() -> aprendizRepository.save(new Aprendiz(documento, nombres, apellidos, estadoAprendiz)));
                aprendiz.setNombres(nombres);
                aprendiz.setApellidos(apellidos);
                aprendiz.setEstado(estadoAprendiz);
                if (aprendiz.getFichas().add(ficha)) aprendizRepository.save(aprendiz);

                String[] competenciaParts = splitCodeAndDescription(competenciaText);
                Competencia competencia = competenciaRepository.findByCodigo(competenciaParts[0])
                        .orElseGet(() -> competenciaRepository.save(new Competencia(competenciaParts[0], competenciaParts[1], programa)));
                String[] resultadoParts = splitCodeAndDescription(resultadoText);
                ResultadoAprendizaje resultado = resultadoRepository.findByCodigo(resultadoParts[0])
                        .orElseGet(() -> resultadoRepository.save(new ResultadoAprendizaje(resultadoParts[0], resultadoParts[1], competencia)));
                JuicioEvaluativo juicio = juicioRepository.findByAprendizDocumentoAndResultadoAprendizajeCodigo(documento, resultadoParts[0])
                        .orElseGet(() -> new JuicioEvaluativo(aprendiz, resultado, EstadoJuicio.valueOf(state)));
                juicio.setAprendiz(aprendiz);
                juicio.setResultadoAprendizaje(resultado);
                juicio.setEstado(EstadoJuicio.valueOf(state));
                juicio.setFechaEvaluacion(parseDate(value(row, headers.get("fecha"))));
                juicio.setFuncionarioRegistro(normalizeOfficial(funcionario));
                juicio.setImportacion(importacion);
                juicioRepository.save(juicio);
                validas++;
            }
        } catch (IOException | RuntimeException ex) {
            errores.add(new ErrorImportacion(0, "archivo", "No fue posible importar el archivo: " + ex.getMessage()));
        }
        return new ResultadoImportacion(tipo, total, validas, total - validas, errores);
    }

    public ResultadoImportacion validar(MultipartFile archivo, TipoImportacion tipo) {
        List<ErrorImportacion> errores = new ArrayList<>();
        int total = 0;
        int validas = 0;
        try (InputStream input = archivo.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() == 0) {
                errores.add(new ErrorImportacion(1, "archivo", "El archivo no contiene filas."));
                return new ResultadoImportacion(tipo, 0, 0, 0, errores);
            }

            int headerRowIndex = findHeaderRow(sheet);
            if (headerRowIndex < 0) {
                for (int sheetIndex = 1; sheetIndex < workbook.getNumberOfSheets() && headerRowIndex < 0; sheetIndex++) {
                    Sheet candidate = workbook.getSheetAt(sheetIndex);
                    int candidateHeader = findHeaderRow(candidate);
                    if (candidateHeader >= 0) {
                        sheet = candidate;
                        headerRowIndex = candidateHeader;
                    }
                }
            }
            if (headerRowIndex < 0) {
                errores.add(new ErrorImportacion(1, "encabezados", "No se encontró la fila de encabezados del reporte de juicios evaluativos."));
                return new ResultadoImportacion(tipo, 0, 0, 0, errores);
            }
            Map<String, Integer> headers = headers(sheet.getRow(headerRowIndex));
            List<String> required = tipo == TipoImportacion.APRENDICES
                    ? List.of("documento", "nombres", "apellidos", "ficha")
                    : List.of("documento", "resultado", "estado");
            for (String requiredHeader : required) {
                if (!headers.containsKey(requiredHeader)) {
                    errores.add(new ErrorImportacion(1, requiredHeader, "Columna obligatoria inexistente."));
                }
            }
            if (!errores.isEmpty()) return new ResultadoImportacion(tipo, 0, 0, 0, errores);

            Set<String> seenDocuments = new HashSet<>();
            Set<String> seenJudgments = new HashSet<>();
            for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                total++;
                if (isBlank(row)) {
                    errores.add(new ErrorImportacion(i + 1, "fila", "La fila está vacía."));
                    continue;
                }
                int before = errores.size();
                String document = value(row, headers.get("documento"));
                if (document.isBlank()) errores.add(new ErrorImportacion(i + 1, "documento", "El documento es obligatorio."));

                if (tipo == TipoImportacion.APRENDICES) {
                    if (value(row, headers.get("nombres")).isBlank()) errores.add(new ErrorImportacion(i + 1, "nombres", "Los nombres son obligatorios."));
                    if (value(row, headers.get("apellidos")).isBlank()) errores.add(new ErrorImportacion(i + 1, "apellidos", "Los apellidos son obligatorios."));
                    if (value(row, headers.get("ficha")).isBlank()) errores.add(new ErrorImportacion(i + 1, "ficha", "La ficha es obligatoria."));
                    if (!document.isBlank() && !seenDocuments.add(document)) errores.add(new ErrorImportacion(i + 1, "documento", "Documento duplicado dentro del archivo."));
                    if (!document.isBlank() && aprendizRepository.existsByDocumento(document)) errores.add(new ErrorImportacion(i + 1, "documento", "El documento ya existe en la base de datos."));
                } else {
                    String result = value(row, headers.get("resultado"));
                    String resultCode = result.trim().split("\\s+", 2)[0].replaceAll("[-–:]$", "");
                    String state = normalizeState(value(row, headers.get("estado")));
                    if (result.isBlank()) errores.add(new ErrorImportacion(i + 1, "resultado", "El resultado de aprendizaje es obligatorio."));
                    if (!Set.of("APROBADO", "PENDIENTE").contains(state)) errores.add(new ErrorImportacion(i + 1, "estado", "El estado debe ser APROBADO o PENDIENTE."));
                    String key = document + "|" + resultCode;
                    if (!document.isBlank() && !result.isBlank() && !seenJudgments.add(key)) errores.add(new ErrorImportacion(i + 1, "juicio", "Juicio repetido dentro del archivo."));
                    if (!result.isBlank() && !resultadoRepository.existsByCodigo(resultCode)) errores.add(new ErrorImportacion(i + 1, "resultado", "El resultado no existe en la base de datos."));
                    if (!document.isBlank() && !result.isBlank() && juicioRepository.existsByAprendizDocumentoAndResultadoAprendizajeCodigo(document, resultCode)) errores.add(new ErrorImportacion(i + 1, "juicio", "El juicio ya existe en la base de datos."));
                }
                if (errores.size() == before) validas++;
            }
        } catch (IOException | RuntimeException ex) {
            errores.add(new ErrorImportacion(0, "archivo", "No fue posible leer el archivo: " + ex.getMessage()));
        }
        return new ResultadoImportacion(tipo, total, validas, total - validas, errores);
    }

    private Map<String, Integer> headers(Row row) {
        Map<String, Integer> result = new HashMap<>();
        if (row == null) return result;
        DataFormatter formatter = new DataFormatter();
        for (Cell cell : row) {
            String normalized = normalize(formatter.formatCellValue(cell));
            if (normalized.contains("document") || normalized.contains("numero")) result.put("documento", cell.getColumnIndex());
            else if (normalized.contains("nombre") && !normalized.contains("apellido")) result.put("nombres", cell.getColumnIndex());
            else if (normalized.contains("apellido")) result.put("apellidos", cell.getColumnIndex());
            else if (normalized.contains("competencia")) result.put("competencia", cell.getColumnIndex());
            else if (normalized.contains("ficha")) result.put("ficha", cell.getColumnIndex());
            else if (normalized.contains("fecha") && normalized.contains("juicio")) result.put("fecha", cell.getColumnIndex());
            else if (normalized.contains("funcionario") && normalized.contains("registro")) result.put("funcionario", cell.getColumnIndex());
            else if (normalized.contains("resultado") || normalized.equals("rap")) result.put("resultado", cell.getColumnIndex());
            else if (normalized.equals("juicio")
                    || normalized.equals("juiciodeevaluacion")
                    || normalized.equals("juicioevaluativo")
                    || normalized.contains("estadodeljuicio")) {
                result.put("estado", cell.getColumnIndex());
            } else if (normalized.equals("estado")) {
                result.put("estadoAprendiz", cell.getColumnIndex());
            }
        }
        return result;
    }

    private int findHeaderRow(Sheet sheet) {
        int limit = Math.min(sheet.getLastRowNum(), 30);
        for (int i = 0; i <= limit; i++) {
            Map<String, Integer> rowHeaders = headers(sheet.getRow(i));
            if (rowHeaders.containsKey("documento") && rowHeaders.containsKey("resultado") && rowHeaders.containsKey("estado")) return i;
        }
        return -1;
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private String normalizeState(String value) {
        String state = normalize(value);
        if (state.contains("aprob")) return "APROBADO";
        if (state.contains("evaluar") || state.contains("pendient")) return "PENDIENTE";
        return state.toUpperCase(Locale.ROOT);
    }

    private String metadata(Sheet sheet, String label) {
        for (int i = 0; i <= Math.min(sheet.getLastRowNum(), 20); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            String key = normalize(value(row, 0));
            if (key.contains(label) || (label.equals("codigo") && key.contains("cogigo"))) return value(row, 2);
        }
        return "SIN_DATOS";
    }

    private String[] splitCodeAndDescription(String text) {
        String[] parts = text.trim().split("\\s*-\\s*", 2);
        if (parts.length == 2 && !parts[0].isBlank()) return new String[] { parts[0].trim(), parts[1].trim() };
        String[] words = text.trim().split("\\s+", 2);
        return new String[] { words[0], words.length > 1 ? words[1].trim() : text.trim() };
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        String date = value.trim().length() >= 10 ? value.trim().substring(0, 10) : value.trim();
        try { return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        catch (DateTimeParseException ex) { return null; }
    }

    private String normalizeOfficial(String value) {
        if (value == null || value.isBlank() || value.trim().equals("-")) return null;
        return value.trim();
    }

    private String optionalValue(Row row, Integer index) {
        return index == null ? "" : value(row, index);
    }

    private String value(Row row, int index) {
        Cell cell = row.getCell(index, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        return new DataFormatter().formatCellValue(cell).trim();
    }

    private boolean isBlank(Row row) {
        if (row == null) return true;
        for (Cell cell : row) if (cell != null && !new DataFormatter().formatCellValue(cell).trim().isBlank()) return false;
        return true;
    }
}
