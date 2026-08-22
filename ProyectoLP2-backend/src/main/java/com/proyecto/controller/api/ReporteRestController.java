package com.proyecto.controller.api;

import com.proyecto.service.ReporteProductoServicio;
import com.proyecto.service.ReporteVentasServicio;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteRestController {
    private final ReporteVentasServicio ventas;
    private final ReporteProductoServicio productos;

    public ReporteRestController(ReporteVentasServicio ventas, ReporteProductoServicio productos) {
        this.ventas = ventas;
        this.productos = productos;
    }

    @GetMapping(value = "/ventas/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> ventas() {
        return pdf(ventas.generarReporte(), "reporte-ventas.pdf");
    }

    @GetMapping(value = "/productos-mas-vendidos/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> productos() {
        return pdf(productos.generarReporte(), "productos-mas-vendidos.pdf");
    }

    private ResponseEntity<byte[]> pdf(byte[] bytes, String nombre) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + nombre)
                .contentType(MediaType.APPLICATION_PDF).body(bytes);
    }
}
