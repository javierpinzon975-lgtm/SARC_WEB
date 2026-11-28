package com.sarc.backend;

import com.sarc.backend.model.Enums;
import com.sarc.backend.dto.LoginRequest;
import com.sarc.backend.dto.PersonalRequest;
import com.sarc.backend.repo.EspecialidadRepository;
import com.sarc.backend.repo.UsuarioRepository;
import com.sarc.backend.service.BusinessException;
import com.sarc.backend.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseMigrationTest {
    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private EspecialidadRepository especialidades;

    @Autowired
    private CommandLineRunner inicializador;

    @Autowired
    private UsuarioService usuarioService;

    @Test
    void separaPersonalEInicializaCuentasSinDuplicarlas() throws Exception {
        inicializador.run();
        inicializador.run();

        assertThat(usuarios.findAllByTipo(Enums.TipoUsuario.MEDICO)).hasSize(15);
        assertThat(usuarios.findAllByTipo(Enums.TipoUsuario.RECEPCIONISTA)).hasSize(3);
        assertThat(usuarios.findAllByTipo(Enums.TipoUsuario.PACIENTE)).isEmpty();
        assertThat(usuarios.findByIdentificacion("1116543809")).isPresent();
        assertThat(usuarios.findByIdentificacion("1100299345")).isPresent();
        assertThat(usuarios.findByIdentificacion("1002294056")).isPresent();
        assertThat(usuarios.findByIdentificacion("1012456781").orElseThrow().getPasswordHash()).isNull();
        assertThat(usuarios.findByIdentificacion("1116543809").orElseThrow().getPasswordHash()).isNull();

        usuarioService.crearPersonal(new PersonalRequest(
                "1012456781", "Alejandro Torres Rojas", Enums.TipoUsuario.MEDICO,
                "MedicoClaveUnica123!",
                especialidades.findByNombreIgnoreCase("Medicina General").orElseThrow().getId()
        ), "test-admin-secret");
        usuarioService.crearPersonal(new PersonalRequest(
                "1116543809", "Carlos Andres Medina", Enums.TipoUsuario.RECEPCIONISTA,
                "RecepcionClaveUnica123!", null
        ), "test-admin-secret");

        assertThat(usuarioService.login(new LoginRequest(
                "Alejandro Torres Rojas", null, "MedicoClaveUnica123!", Enums.TipoUsuario.MEDICO
        )).tipo()).isEqualTo("MEDICO");
        assertThat(usuarioService.login(new LoginRequest(
                "Carlos Andres Medina", null, "RecepcionClaveUnica123!", Enums.TipoUsuario.RECEPCIONISTA
        )).tipo()).isEqualTo("RECEPCIONISTA");

        usuarioService.crearPersonal(new PersonalRequest(
                "1012456781", "Alejandro Torres Rojas", Enums.TipoUsuario.MEDICO,
                "OtraClaveIndividual456!",
                especialidades.findByNombreIgnoreCase("Medicina General").orElseThrow().getId()
        ), "test-admin-secret");
        assertThatThrownBy(() -> usuarioService.login(new LoginRequest(
                "Alejandro Torres Rojas", null, "MedicoClaveUnica123!", Enums.TipoUsuario.MEDICO
        ))).isInstanceOf(BusinessException.class);
        assertThat(usuarioService.login(new LoginRequest(
                "Alejandro Torres Rojas", null, "OtraClaveIndividual456!", Enums.TipoUsuario.MEDICO
        )).tipo()).isEqualTo("MEDICO");

        inicializador.run();
        assertThat(usuarioService.login(new LoginRequest(
                "Alejandro Torres Rojas", null, "OtraClaveIndividual456!", Enums.TipoUsuario.MEDICO
        )).tipo()).isEqualTo("MEDICO");
    }
}
