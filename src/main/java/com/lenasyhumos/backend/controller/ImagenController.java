
package com.lenasyhumos.backend.controller;

import com.lenasyhumos.backend.service.CloudinaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/imagenes")
@CrossOrigin(origins = "http://localhost:5173")
public class ImagenController {

    private final CloudinaryService cloudinaryService;

    public ImagenController(CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
    }

    @PostMapping("/subir")
    public ResponseEntity<?> subirImagen(
            @RequestParam("archivo") MultipartFile archivo) {

        try {
            String url = cloudinaryService.subirImagen(archivo);

            return ResponseEntity.ok(
                Map.of("mensaje", "Imagen subida correctamente", "url", url)
            );

        } catch (IOException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("mensaje", e.getMessage())
            );
        }
    }
}
