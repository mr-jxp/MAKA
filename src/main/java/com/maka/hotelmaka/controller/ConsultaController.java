package com.maka.hotelmaka.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.maka.hotelmaka.entity.Reserva;
import com.maka.hotelmaka.entity.ReservaServicio;
import com.maka.hotelmaka.repository.ClienteRepository;
import com.maka.hotelmaka.repository.ReservaRepository;
import com.maka.hotelmaka.repository.ReservaServicioRepository;

@Controller
public class ConsultaController {

    private final ClienteRepository clienteRepository;
    private final ReservaRepository reservaRepository;
    private final ReservaServicioRepository reservaServicioRepository;

    public ConsultaController(ClienteRepository clienteRepository,
                              ReservaRepository reservaRepository,
                              ReservaServicioRepository reservaServicioRepository) {
        this.clienteRepository = clienteRepository;
        this.reservaRepository = reservaRepository;
        this.reservaServicioRepository = reservaServicioRepository;
    }

    @GetMapping("/consultas")
    public String consultas(Model model, Authentication authentication) {
        agregarDatosUsuario(model, authentication);
        return "consultas";
    }

    @GetMapping("/consulta-cliente")
    public String consultaCliente(@RequestParam(required = false) String dni,
                                  Model model,
                                  Authentication authentication) {

        if (dni != null && !dni.isEmpty()) {
            model.addAttribute("clienteEncontrado", clienteRepository.buscarClientePorDni(dni).orElse(null));
            model.addAttribute("dniBuscado", dni);
        }

        agregarDatosUsuario(model, authentication);
        return "consulta-cliente";
    }

    @GetMapping("/consulta-reserva")
    public String consultaReserva(@RequestParam(required = false) String dni,
                                  Model model,
                                  Authentication authentication) {

        if (dni != null && !dni.isEmpty()) {
            model.addAttribute("reservasEncontradas", reservaRepository.buscarReservasPorDni(dni));
            model.addAttribute("dniBuscado", dni);
        }

        agregarDatosUsuario(model, authentication);
        return "consulta-reserva";
    }

    @GetMapping("/consulta-servicio")
    public String consultaServicio(@RequestParam(required = false) String dni,
                                   Model model,
                                   Authentication authentication) {

        if (dni != null && !dni.isEmpty()) {
            List<ReservaServicio> serviciosCliente = reservaServicioRepository.findAll()
                    .stream()
                    .filter(rs -> rs.getReserva().getCliente().getDni().equals(dni))
                    .toList();

            model.addAttribute("serviciosCliente", serviciosCliente);
            model.addAttribute("dniBuscado", dni);
        }

        agregarDatosUsuario(model, authentication);
        return "consulta-servicio";
    }

    @GetMapping("/consulta-actividad")
    public String consultaActividad(@RequestParam(required = false) String dni,
                                    Model model,
                                    Authentication authentication) {

        if (dni != null && !dni.isEmpty()) {
            List<Reserva> reservas = reservaRepository.buscarReservasPorDni(dni);

            List<ReservaServicio> serviciosCliente = reservaServicioRepository.findAll()
                    .stream()
                    .filter(rs -> rs.getReserva().getCliente().getDni().equals(dni))
                    .toList();

            model.addAttribute("reservasEncontradas", reservas);
            model.addAttribute("serviciosCliente", serviciosCliente);
            model.addAttribute("dniBuscado", dni);
        }

        agregarDatosUsuario(model, authentication);
        return "consulta-actividad";
    }

    private void agregarDatosUsuario(Model model, Authentication authentication) {
        String usuario = authentication.getName();

        String rol = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("");

        model.addAttribute("rol", "ROLE_ADMIN".equals(rol) ? "Administrador" : "Recepcionista");
        model.addAttribute("usuario", usuario);
    }
}