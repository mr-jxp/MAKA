package com.maka.hotelmaka.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.maka.hotelmaka.entity.Reserva;
import com.maka.hotelmaka.entity.ReservaServicio;
import com.maka.hotelmaka.entity.Servicio;
import com.maka.hotelmaka.repository.ReservaRepository;
import com.maka.hotelmaka.repository.ReservaServicioRepository;
import com.maka.hotelmaka.repository.ServicioRepository;

@Controller
public class ServicioController {

    private final ReservaRepository reservaRepository;
    private final ServicioRepository servicioRepository;
    private final ReservaServicioRepository reservaServicioRepository;

    public ServicioController(
            ReservaRepository reservaRepository,
            ServicioRepository servicioRepository,
            ReservaServicioRepository reservaServicioRepository) {

        this.reservaRepository = reservaRepository;
        this.servicioRepository = servicioRepository;
        this.reservaServicioRepository = reservaServicioRepository;
    }

    @GetMapping("/servicios")
    public String servicios(Model model, Authentication authentication) {

        model.addAttribute("reservas", reservaRepository.findAll());
        model.addAttribute("servicios", servicioRepository.findAll());
        model.addAttribute("consumos", reservaServicioRepository.findAll());
        agregarDatosUsuario(model, authentication);

        return "servicios";
    }

    @PostMapping("/guardar-servicio")
    public String guardarServicio(
            @RequestParam("reservaId") Integer reservaId,
            @RequestParam("servicioId") Integer servicioId,
            @RequestParam("cantidad") Integer cantidad
    ) {
        Reserva reserva = reservaRepository.findById(reservaId).orElseThrow();
        Servicio servicio = servicioRepository.findById(servicioId).orElseThrow();

        ReservaServicio consumo = new ReservaServicio();
        consumo.setReserva(reserva);
        consumo.setServicio(servicio);
        consumo.setCantidad(cantidad);

        reservaServicioRepository.save(consumo);

        return "redirect:/servicios";
    }

    @GetMapping("/eliminar-servicio/{id}")
    public String eliminarServicio(@PathVariable Integer id) {
        reservaServicioRepository.deleteById(id);
        return "redirect:/servicios";
    }

    @GetMapping("/editar-servicio/{id}")
    public String editarServicio(@PathVariable Integer id,
                                 Model model,
                                 Authentication authentication) {

        ReservaServicio consumo = reservaServicioRepository.findById(id).orElseThrow();

        model.addAttribute("consumo", consumo);
        model.addAttribute("servicios", servicioRepository.findAll());
        agregarDatosUsuario(model, authentication);

        return "editar-servicio";
    }

    @PostMapping("/actualizar-servicio")
    public String actualizarServicio(
            @RequestParam Integer id,
            @RequestParam Integer servicioId,
            @RequestParam Integer cantidad
    ) {
        ReservaServicio consumo = reservaServicioRepository.findById(id).orElseThrow();
        Servicio servicio = servicioRepository.findById(servicioId).orElseThrow();

        consumo.setServicio(servicio);
        consumo.setCantidad(cantidad);

        reservaServicioRepository.save(consumo);

        return "redirect:/servicios";
    }

    private void agregarDatosUsuario(Model model, Authentication authentication) {
        String usuario = authentication.getName();

        String rol = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("");

        if ("ROLE_ADMIN".equals(rol)) {
            model.addAttribute("rol", "Administrador");
        } else {
            model.addAttribute("rol", "Recepcionista");
        }

        model.addAttribute("usuario", usuario);
    }
}