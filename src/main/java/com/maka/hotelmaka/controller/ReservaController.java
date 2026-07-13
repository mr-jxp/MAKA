package com.maka.hotelmaka.controller;

import java.time.LocalDate;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.maka.hotelmaka.entity.Cliente;
import com.maka.hotelmaka.entity.Habitacion;
import com.maka.hotelmaka.entity.Reserva;
import com.maka.hotelmaka.repository.ClienteRepository;
import com.maka.hotelmaka.repository.HabitacionRepository;
import com.maka.hotelmaka.repository.ReservaRepository;
import com.maka.hotelmaka.repository.ReservaServicioRepository;

import jakarta.transaction.Transactional;

@Controller
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final HabitacionRepository habitacionRepository;
    private final ReservaServicioRepository reservaServicioRepository;

    public ReservaController(ReservaRepository reservaRepository,
                             ClienteRepository clienteRepository,
                             HabitacionRepository habitacionRepository,
                             ReservaServicioRepository reservaServicioRepository) {
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.habitacionRepository = habitacionRepository;
        this.reservaServicioRepository = reservaServicioRepository;
    }

    @GetMapping("/reservas")
    public String listarReservas(Model model, Authentication authentication) {
        model.addAttribute("reservas", reservaRepository.findAll());
        agregarDatosUsuario(model, authentication);
        return "reservas";
    }

    @GetMapping("/nueva-reserva")
    public String nuevaReserva(Model model, Authentication authentication) {
        model.addAttribute("habitaciones", habitacionRepository.findByEstado("Disponible"));
        agregarDatosUsuario(model, authentication);
        return "nueva-reserva";
    }

    @PostMapping("/guardar-reserva")
    public String guardarReserva(@RequestParam String nombre,
                                 @RequestParam String dni,
                                 @RequestParam String telefono,
                                 @RequestParam Integer habitacionId,
                                 @RequestParam String fechaEntrada,
                                 @RequestParam String fechaSalida,
                                 Model model,
                                 Authentication authentication) {

        LocalDate entrada = LocalDate.parse(fechaEntrada);
        LocalDate salida = LocalDate.parse(fechaSalida);
        LocalDate hoy = LocalDate.now();

        if (!dni.matches("\\d{8}") || dni.matches("(\\d)\\1{7}")) {
            model.addAttribute("error", "DNI inválido.");
            prepararFormulario(model, authentication);
            return "nueva-reserva";
        }

        if (!telefono.matches("9\\d{8}") || telefono.matches("(\\d)\\1{8}")) {
            model.addAttribute("error", "Teléfono inválido.");
            prepararFormulario(model, authentication);
            return "nueva-reserva";
        }

        if (clienteRepository.existsByDni(dni)) {
    model.addAttribute("error", "Ya existe un cliente registrado con ese DNI.");
    prepararFormulario(model, authentication);
    return "nueva-reserva";
}

if (clienteRepository.existsByTelefono(telefono)) {
    model.addAttribute("error", "Ya existe un cliente registrado con ese teléfono.");
    prepararFormulario(model, authentication);
    return "nueva-reserva";
}

        if (entrada.isBefore(hoy)) {
            model.addAttribute("error", "La fecha de entrada no puede ser anterior a la fecha actual.");
            prepararFormulario(model, authentication);
            return "nueva-reserva";
        }

        if (!salida.isAfter(entrada)) {
            model.addAttribute("error", "La fecha de salida debe ser posterior a la fecha de entrada.");
            prepararFormulario(model, authentication);
            return "nueva-reserva";
        }

        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setDni(dni);
        cliente.setTelefono(telefono);
        clienteRepository.save(cliente);

        Habitacion habitacion = habitacionRepository.findById(habitacionId).orElseThrow();
        habitacion.setEstado("Ocupada");
        habitacionRepository.save(habitacion);

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaEntrada(entrada);
        reserva.setFechaSalida(salida);
        reserva.setEstado("Activa");
        reservaRepository.save(reserva);

        return "redirect:/reservas";
    }

    @GetMapping("/editar-reserva/{id}")
    public String editarReserva(@PathVariable Integer id,
                                Model model,
                                Authentication authentication) {
        Reserva reserva = reservaRepository.findById(id).orElseThrow();
        model.addAttribute("reserva", reserva);
        agregarDatosUsuario(model, authentication);
        return "editar-reserva";
    }

    @PostMapping("/actualizar-reserva")
    public String actualizarReserva(@RequestParam Integer id,
                                    @RequestParam String fechaSalida,
                                    Model model,
                                    Authentication authentication) {

        Reserva reserva = reservaRepository.findById(id).orElseThrow();
        LocalDate salida = LocalDate.parse(fechaSalida);

        if (!salida.isAfter(reserva.getFechaEntrada())) {
            model.addAttribute("error", "La fecha de salida debe ser posterior a la fecha de entrada.");
            model.addAttribute("reserva", reserva);
            agregarDatosUsuario(model, authentication);
            return "editar-reserva";
        }

        reserva.setFechaSalida(salida);
        reservaRepository.save(reserva);

        return "redirect:/reservas";
    }

    @GetMapping("/cancelar-reserva/{id}/{habitacionId}")
    public String cancelarReserva(@PathVariable Integer id,
                                  @PathVariable Integer habitacionId) {

        Reserva reserva = reservaRepository.findById(id).orElseThrow();
        reserva.setEstado("Cancelada");
        reservaRepository.save(reserva);

        Habitacion habitacion = habitacionRepository.findById(habitacionId).orElseThrow();
        habitacion.setEstado("Disponible");
        habitacionRepository.save(habitacion);

        return "redirect:/reservas";
    }

    @Transactional
    @GetMapping("/eliminar-reserva/{id}/{habitacionId}")
    public String eliminarReserva(@PathVariable Integer id,
                                  @PathVariable Integer habitacionId) {

        Reserva reserva = reservaRepository.findById(id).orElseThrow();
        Integer clienteId = reserva.getCliente().getId();

        reservaServicioRepository.deleteByReservaId(id);
        reservaRepository.deleteById(id);
        clienteRepository.deleteById(clienteId);

        Habitacion habitacion = habitacionRepository.findById(habitacionId).orElseThrow();
        habitacion.setEstado("Disponible");
        habitacionRepository.save(habitacion);

        return "redirect:/reservas";
    }

    private void prepararFormulario(Model model, Authentication authentication) {
        model.addAttribute("habitaciones", habitacionRepository.findByEstado("Disponible"));
        agregarDatosUsuario(model, authentication);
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