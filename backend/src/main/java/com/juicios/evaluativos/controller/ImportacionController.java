package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Importacion;
import com.juicios.evaluativos.service.ImportacionService;
import com.juicios.evaluativos.dto.ResultadoImportacion;
import com.juicios.evaluativos.dto.TipoImportacion;
import com.juicios.evaluativos.importer.ImportValidationService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/importaciones") @CrossOrigin(origins = "http://localhost:5173")
public class ImportacionController extends CrudController<Importacion> {
    private final ImportValidationService validationService;
    public ImportacionController(ImportacionService s, ImportValidationService validationService) {
        super(s);
        this.validationService = validationService;
    }

    @PostMapping("/preview")
    public ResultadoImportacion preview(@RequestParam("archivo") MultipartFile archivo,
                                        @RequestParam TipoImportacion tipo) {
        return validationService.validar(archivo, tipo);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultadoImportacion importar(@RequestParam("archivo") MultipartFile archivo,
                                         @RequestParam TipoImportacion tipo) {
        return validationService.importar(archivo, tipo);
    }
}
