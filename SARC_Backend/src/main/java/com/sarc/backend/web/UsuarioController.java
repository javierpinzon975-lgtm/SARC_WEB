package com.sarc.backend.web;

import com.sarc.backend.dto.LoginRequest;
import com.sarc.backend.dto.PersonalAccountResponse;
import com.sarc.backend.dto.PasswordUpdateRequest;
import com.sarc.backend.dto.PersonalRequest;
import com.sarc.backend.dto.UsuarioRequest;
import com.sarc.backend.dto.UsuarioResponse;
import com.sarc.backend.model.Enums;
import com.sarc.backend.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest solicitud) {
        return usuarios.crear(solicitud);
    }

    @PostMapping("/personal")
    public UsuarioResponse crearPersonal(
            @Valid @RequestBody PersonalRequest solicitud,
            @RequestHeader(name = "X-Admin-Password", required = false) String claveAdmin
    ) {
        return usuarios.crearPersonal(solicitud, claveAdmin);
    }

    @GetMapping("/personal")
    public List<PersonalAccountResponse> listarPersonal(
            @RequestHeader(name = "X-Admin-Password", required = false) String claveAdmin
    ) {
        return usuarios.listarPersonal(claveAdmin);
    }

    @PutMapping("/personal/{id}/password")
    public PersonalAccountResponse actualizarPasswordPersonal(
            @PathVariable Long id,
            @Valid @RequestBody PasswordUpdateRequest solicitud,
            @RequestHeader(name = "X-Admin-Password", required = false) String claveAdmin
    ) {
        return usuarios.actualizarPasswordPersonal(id, solicitud.password(), claveAdmin);
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest solicitud) {
        return usuarios.login(solicitud);
    }

    @GetMapping
    public List<UsuarioResponse> all(@RequestParam(name = "tipo", required = false) Enums.TipoUsuario tipo) {
        return usuarios.all(tipo);
    }

    @GetMapping("/medicos")
    public List<UsuarioResponse> medicos() {
        return usuarios.all(Enums.TipoUsuario.MEDICO);
    }
}
