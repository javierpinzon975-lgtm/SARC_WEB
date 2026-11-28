package com.sarc.backend.dto;

import com.sarc.backend.model.Usuario;

public record PersonalAccountResponse(
        Long id,
        String identificacion,
        String nombre,
        String tipo,
        Long especialidadId,
        String especialidad
) {
    public static PersonalAccountResponse from(Usuario usuario) {
        return new PersonalAccountResponse(
                usuario.getId(),
                usuario.getIdentificacion(),
                usuario.getNombre(),
                usuario.getTipo().name(),
                usuario.getEspecialidad() == null ? null : usuario.getEspecialidad().getId(),
                usuario.getEspecialidad() == null ? null : usuario.getEspecialidad().getNombre()
        );
    }
}
