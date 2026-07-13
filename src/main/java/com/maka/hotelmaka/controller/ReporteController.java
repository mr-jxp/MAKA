package com.maka.hotelmaka.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.maka.hotelmaka.entity.Cliente;
import com.maka.hotelmaka.entity.Habitacion;
import com.maka.hotelmaka.entity.Reserva;
import com.maka.hotelmaka.entity.Servicio;
import com.maka.hotelmaka.repository.ClienteRepository;
import com.maka.hotelmaka.repository.HabitacionRepository;
import com.maka.hotelmaka.repository.ReservaRepository;
import com.maka.hotelmaka.repository.ServicioRepository;

@Controller
public class ReporteController {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final HabitacionRepository habitacionRepository;
    private final ServicioRepository servicioRepository;

    public ReporteController(ReservaRepository reservaRepository,
                             ClienteRepository clienteRepository,
                             HabitacionRepository habitacionRepository,
                             ServicioRepository servicioRepository) {
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.habitacionRepository = habitacionRepository;
        this.servicioRepository = servicioRepository;
    }

    @GetMapping("/reportes")
    public String reportes(@RequestParam(required = false, defaultValue = "reservas") String tipo,
                           @RequestParam(required = false) String inicio,
                           @RequestParam(required = false) String fin,
                           Model model,
                           Authentication authentication) {

        List<Reserva> reservasBase;

        if (inicio != null && fin != null && !inicio.isEmpty() && !fin.isEmpty()) {
            LocalDate fechaInicio = LocalDate.parse(inicio);
            LocalDate fechaFin = LocalDate.parse(fin);
            reservasBase = reservaRepository.findByFechaEntradaBetween(fechaInicio, fechaFin);

            model.addAttribute("inicio", inicio);
            model.addAttribute("fin", fin);
        } else {
            reservasBase = reservaRepository.findAll();
        }

        List<Reserva> reservasActivas = reservasBase.stream()
                .filter(r -> "Activa".equalsIgnoreCase(r.getEstado()))
                .toList();

        BigDecimal ingresoEstimado = calcularTotal(reservasActivas);
        BigDecimal maximoReserva = calcularMaximo(reservasActivas);
        BigDecimal minimoReserva = calcularMinimo(reservasActivas);
        BigDecimal promedioReserva = calcularPromedio(reservasActivas);

        model.addAttribute("tipo", tipo);
        model.addAttribute("totalReservas", reservaRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("habitacionesDisponibles", habitacionRepository.countByEstado("Disponible"));
        model.addAttribute("habitacionesOcupadas", habitacionRepository.countByEstado("Ocupada"));
        model.addAttribute("totalServicios", servicioRepository.count());

        model.addAttribute("ingresoEstimado", ingresoEstimado);
        model.addAttribute("maximoReserva", maximoReserva);
        model.addAttribute("minimoReserva", minimoReserva);
        model.addAttribute("promedioReserva", promedioReserva);

        if ("reservas".equals(tipo)) {
            model.addAttribute("reservasFiltradas", reservasActivas);
            model.addAttribute("cantidadFiltrada", reservasActivas.size());
        }

        if ("ingresos".equals(tipo)) {
            model.addAttribute("reservasIngresos", reservasActivas);
            model.addAttribute("cantidadFiltrada", reservasActivas.size());
        }

        if ("habitaciones".equals(tipo)) {
            List<Habitacion> habitaciones = habitacionRepository.findAll();
            model.addAttribute("habitacionesLista", habitaciones);
            model.addAttribute("cantidadFiltrada", habitaciones.size());
        }

        if ("clientes".equals(tipo)) {
            List<Cliente> clientes = clienteRepository.findAll();
            model.addAttribute("clientesLista", clientes);
            model.addAttribute("cantidadFiltrada", clientes.size());
        }

        if ("servicios".equals(tipo)) {
            List<Servicio> servicios = servicioRepository.findAll();
            model.addAttribute("serviciosLista", servicios);
            model.addAttribute("cantidadFiltrada", servicios.size());
        }

        if ("canceladas".equals(tipo)) {
            List<Reserva> canceladas = reservasBase.stream()
                    .filter(r -> "Cancelada".equalsIgnoreCase(r.getEstado()))
                    .toList();

            model.addAttribute("reservasCanceladas", canceladas);
            model.addAttribute("cantidadFiltrada", canceladas.size());
        }

        agregarDatosUsuario(model, authentication);

        return "reportes";
    }

    private BigDecimal calcularTotal(List<Reserva> reservas) {
        return reservas.stream()
                .map(r -> r.getHabitacion().getPrecio())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcularMaximo(List<Reserva> reservas) {
        return reservas.stream()
                .map(r -> r.getHabitacion().getPrecio())
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal calcularMinimo(List<Reserva> reservas) {
        return reservas.stream()
                .map(r -> r.getHabitacion().getPrecio())
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal calcularPromedio(List<Reserva> reservas) {
        if (reservas.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return calcularTotal(reservas)
                .divide(BigDecimal.valueOf(reservas.size()), 2, RoundingMode.HALF_UP);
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