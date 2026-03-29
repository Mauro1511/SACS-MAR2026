package com.sacs.sacs_api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/documentos")

public class DocumentoController {

    private List<Documento> documentos = new ArrayList<>();

    @GetMapping
    public List<Documento> listar() {
        return documentos;
    }

    @PostMapping
    public Documento crear(@RequestBody Documento doc) {
        doc.setId((long) (documentos.size() + 1));
        documentos.add(doc);
        return doc;
    }

    @GetMapping("/{id}")
    public Documento obtener(@PathVariable Long id) {
        return documentos.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
