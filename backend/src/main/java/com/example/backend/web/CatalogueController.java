package com.example.backend.web;

import com.example.backend.dto.CatalogueDtos;
import com.example.backend.service.CatalogueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogueController {
    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/categories")
    public List<CatalogueDtos.CategorieDto> categories() {
        return catalogueService.categories();
    }

    @GetMapping("/lieux")
    public List<CatalogueDtos.LieuDto> lieux(
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String quartier) {
        return catalogueService.lieux(ville, quartier);
    }

    @GetMapping("/lieux/villes")
    public List<String> villes() {
        return catalogueService.villes();
    }

    @GetMapping("/lieux/quartiers")
    public List<String> quartiers(@RequestParam(required = false) String ville) {
        return catalogueService.quartiers(ville);
    }

    @GetMapping("/etablissements")
    public List<CatalogueDtos.EtablissementDto> etablissements(
            @RequestParam(required = false) Integer categorieId,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String quartier,
            @RequestParam(required = false, name = "q") String recherche,
            @RequestParam(required = false) Boolean statut) {
        return catalogueService.etablissements(
                categorieId, categorie, ville, quartier, recherche, statut);
    }

    @GetMapping("/etablissements/{id}")
    public CatalogueDtos.EtablissementDto etablissement(@PathVariable Integer id) {
        return catalogueService.etablissement(id);
    }

    @GetMapping("/etablissements/{id}/services")
    public List<CatalogueDtos.ServiceDto> services(@PathVariable Integer id) {
        return catalogueService.services(id);
    }

    @GetMapping("/services/{id}")
    public CatalogueDtos.ServiceDto service(@PathVariable Integer id) {
        return catalogueService.service(id);
    }

    @GetMapping("/services/{id}/file")
    public CatalogueDtos.FileInfoDto fileService(@PathVariable Integer id) {
        return catalogueService.fileForService(id);
    }

    @GetMapping("/files/{id}")
    public CatalogueDtos.FileInfoDto file(@PathVariable Integer id) {
        return catalogueService.file(id);
    }
}
