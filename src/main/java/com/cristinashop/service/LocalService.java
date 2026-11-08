
package com.cristinashop.service;

import com.cristinashop.model.Local;
import com.cristinashop.repository.LocalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LocalService {

    private final LocalRepository localRepository;

    public LocalService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public List<Local> listarActivos() {
        return localRepository.findByActivoTrueOrderByZonaAscNombreAsc();
    }

    public List<Local> listarTodos() {
        return localRepository.findAllByOrderByZonaAscNombreAsc();
    }

    public List<Local> listarPorZona(String zona) {
        return localRepository.findByZonaAndActivoTrueOrderByNombreAsc(
                zona.toUpperCase()
        );
    }

    public Optional<Local> buscarPorId(Long id) {
        return localRepository.findById(id);
    }

    @Transactional
    public Local guardar(Local local) {
        validarLocal(local);

        local.setZona(local.getZona().trim().toUpperCase());
        return localRepository.save(local);
    }

    @Transactional
    public void eliminar(Long id) {
        Local local = localRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el local."
                ));

        local.setActivo(false);
        localRepository.save(local);
    }

    private void validarLocal(Local local) {

        if (local.getNombre() == null || local.getNombre().isBlank()) {
            throw new IllegalArgumentException("Ingresa el nombre del local.");
        }

        if (local.getZona() == null ||
                !List.of("NORTE", "CENTRO", "SUR")
                        .contains(local.getZona().trim().toUpperCase())) {
            throw new IllegalArgumentException(
                    "La zona debe ser NORTE, CENTRO o SUR."
            );
        }

        if (local.getDireccion() == null ||
                local.getDireccion().isBlank()) {
            throw new IllegalArgumentException("Ingresa la dirección.");
        }
    }
}
