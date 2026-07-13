package com.maka.hotelmaka.controller;

import java.awt.Color;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.maka.hotelmaka.entity.Cliente;
import com.maka.hotelmaka.entity.Habitacion;
import com.maka.hotelmaka.entity.Reserva;
import com.maka.hotelmaka.entity.Servicio;
import com.maka.hotelmaka.repository.ClienteRepository;
import com.maka.hotelmaka.repository.HabitacionRepository;
import com.maka.hotelmaka.repository.ReservaRepository;
import com.maka.hotelmaka.repository.ServicioRepository;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ReportePdfController {

    private final ReservaRepository reservaRepository;
    private final HabitacionRepository habitacionRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;

    public ReportePdfController(ReservaRepository reservaRepository,
                                HabitacionRepository habitacionRepository,
                                ClienteRepository clienteRepository,
                                ServicioRepository servicioRepository) {
        this.reservaRepository = reservaRepository;
        this.habitacionRepository = habitacionRepository;
        this.clienteRepository = clienteRepository;
        this.servicioRepository = servicioRepository;
    }

    @GetMapping("/reportes/pdf/clientes")
    public void reporteClientes(HttpServletResponse response) throws IOException {

        List<Cliente> clientes = clienteRepository.findAll();

        iniciarPdf(response, "reporte_clientes_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE CLIENTES");

        Paragraph fecha = new Paragraph(
                "Reporte generado: " + LocalDateTime.now(),
                FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY)
        );

        fecha.setAlignment(Element.ALIGN_CENTER);
        fecha.setSpacingAfter(20);
        document.add(fecha);

        resumen(document, "Total de clientes registrados: " + clientes.size());

        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 4, 3, 3});

        header(tabla, "ID");
        header(tabla, "Nombre");
        header(tabla, "DNI");
        header(tabla, "Teléfono");

        for (Cliente c : clientes) {
            cell(tabla, String.valueOf(c.getId()));
            cell(tabla, c.getNombre());
            cell(tabla, c.getDni());
            cell(tabla, c.getTelefono());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    @GetMapping("/reportes/pdf/servicios")
    public void reporteServicios(HttpServletResponse response) throws IOException {

        List<Servicio> servicios = servicioRepository.findAll();

        BigDecimal totalServicios = servicios.stream()
                .map(Servicio::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        iniciarPdf(response, "reporte_servicios_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE SERVICIOS");

        Paragraph fecha = new Paragraph(
                "Reporte generado: " + LocalDateTime.now(),
                FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY)
        );

        fecha.setAlignment(Element.ALIGN_CENTER);
        fecha.setSpacingAfter(20);
        document.add(fecha);

        resumen(document, "Total de servicios registrados: " + servicios.size()
                + "     |     Valor total referencial: S/ " + totalServicios);

        PdfPTable tabla = new PdfPTable(3);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 5, 3});

        header(tabla, "ID");
        header(tabla, "Servicio");
        header(tabla, "Precio");

        for (Servicio s : servicios) {
            cell(tabla, String.valueOf(s.getId()));
            cell(tabla, s.getNombre());
            cell(tabla, "S/ " + s.getPrecio());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    @GetMapping("/reportes/pdf/reservas")
    public void reporteReservas(@RequestParam(required = false) String inicio,
                                @RequestParam(required = false) String fin,
                                HttpServletResponse response) throws IOException {

        List<Reserva> reservas = obtenerReservas(inicio, fin)
                .stream()
                .filter(r -> "Activa".equalsIgnoreCase(r.getEstado()))
                .toList();

        BigDecimal total = reservas.stream()
                .map(r -> r.getHabitacion().getPrecio())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        iniciarPdf(response, "reporte_reservas_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE RESERVAS");
        subtitulo(document, inicio, fin);

        resumen(document, "Total de reservas: " + reservas.size()
                + "     |     Ingreso estimado: S/ " + total);

        PdfPTable tabla = new PdfPTable(7);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 3, 2, 2, 2, 2, 2});

        header(tabla, "ID");
        header(tabla, "Cliente");
        header(tabla, "Habitación");
        header(tabla, "Tipo");
        header(tabla, "Entrada");
        header(tabla, "Salida");
        header(tabla, "Precio");

        for (Reserva r : reservas) {
            cell(tabla, String.valueOf(r.getId()));
            cell(tabla, r.getCliente().getNombre());
            cell(tabla, r.getHabitacion().getNumero());
            cell(tabla, r.getHabitacion().getTipo());
            cell(tabla, r.getFechaEntrada().toString());
            cell(tabla, r.getFechaSalida().toString());
            cell(tabla, "S/ " + r.getHabitacion().getPrecio());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    @GetMapping("/reportes/pdf/ingresos")
    public void reporteIngresos(@RequestParam(required = false) String inicio,
                                @RequestParam(required = false) String fin,
                                HttpServletResponse response) throws IOException {

        List<Reserva> reservas = obtenerReservas(inicio, fin)
                .stream()
                .filter(r -> "Activa".equalsIgnoreCase(r.getEstado()))
                .toList();

        BigDecimal ingresoTotal = reservas.stream()
                .map(r -> r.getHabitacion().getPrecio())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        iniciarPdf(response, "reporte_ingresos_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE INGRESOS");
        subtitulo(document, inicio, fin);

        resumen(document, "Reservas activas evaluadas: " + reservas.size()
                + "     |     Ingreso total estimado: S/ " + ingresoTotal);

        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 3, 2, 2, 2, 2});

        header(tabla, "ID");
        header(tabla, "Cliente");
        header(tabla, "Habitación");
        header(tabla, "Fecha entrada");
        header(tabla, "Fecha salida");
        header(tabla, "Total pagado");

        for (Reserva r : reservas) {
            cell(tabla, String.valueOf(r.getId()));
            cell(tabla, r.getCliente().getNombre());
            cell(tabla, r.getHabitacion().getNumero());
            cell(tabla, r.getFechaEntrada().toString());
            cell(tabla, r.getFechaSalida().toString());
            cell(tabla, "S/ " + r.getHabitacion().getPrecio());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    @GetMapping("/reportes/pdf/habitaciones")
    public void reporteHabitaciones(HttpServletResponse response) throws IOException {

        List<Habitacion> habitaciones = habitacionRepository.findAll();

        long disponibles = habitaciones.stream()
                .filter(h -> "Disponible".equalsIgnoreCase(h.getEstado()))
                .count();

        long ocupadas = habitaciones.stream()
                .filter(h -> "Ocupada".equalsIgnoreCase(h.getEstado()))
                .count();

        long mantenimiento = habitaciones.stream()
                .filter(h -> "Mantenimiento".equalsIgnoreCase(h.getEstado()))
                .count();

        iniciarPdf(response, "reporte_habitaciones_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE HABITACIONES");

        Paragraph fecha = new Paragraph(
                "Reporte generado: " + LocalDateTime.now(),
                FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY)
        );

        fecha.setAlignment(Element.ALIGN_CENTER);
        fecha.setSpacingAfter(20);
        document.add(fecha);

        resumen(document,
                "Total habitaciones: " + habitaciones.size()
                        + "     |     Disponibles: " + disponibles
                        + "     |     Ocupadas: " + ocupadas
                        + "     |     Mantenimiento: " + mantenimiento
        );

        PdfPTable tabla = new PdfPTable(5);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 2, 3, 2, 2});

        header(tabla, "ID");
        header(tabla, "Número");
        header(tabla, "Tipo");
        header(tabla, "Precio");
        header(tabla, "Estado");

        for (Habitacion h : habitaciones) {
            cell(tabla, String.valueOf(h.getId()));
            cell(tabla, h.getNumero());
            cell(tabla, h.getTipo());
            cell(tabla, "S/ " + h.getPrecio());
            cell(tabla, h.getEstado());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    @GetMapping("/reportes/pdf/canceladas")
    public void reporteCanceladas(@RequestParam(required = false) String inicio,
                                  @RequestParam(required = false) String fin,
                                  HttpServletResponse response) throws IOException {

        List<Reserva> canceladas = obtenerReservas(inicio, fin)
                .stream()
                .filter(r -> "Cancelada".equalsIgnoreCase(r.getEstado()))
                .toList();

        iniciarPdf(response, "reporte_reservas_canceladas_hotel_maka.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        titulo(document, "HOTEL MAKA - REPORTE DE RESERVAS CANCELADAS");
        subtitulo(document, inicio, fin);

        resumen(document, "Total de reservas canceladas: " + canceladas.size());

        PdfPTable tabla = new PdfPTable(7);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1, 3, 2, 2, 2, 2, 2});

        header(tabla, "ID");
        header(tabla, "Cliente");
        header(tabla, "DNI");
        header(tabla, "Habitación");
        header(tabla, "Entrada");
        header(tabla, "Salida");
        header(tabla, "Estado");

        for (Reserva r : canceladas) {
            cell(tabla, String.valueOf(r.getId()));
            cell(tabla, r.getCliente().getNombre());
            cell(tabla, r.getCliente().getDni());
            cell(tabla, r.getHabitacion().getNumero());
            cell(tabla, r.getFechaEntrada().toString());
            cell(tabla, r.getFechaSalida().toString());
            cell(tabla, r.getEstado());
        }

        document.add(tabla);
        pie(document);
        document.close();
    }

    private List<Reserva> obtenerReservas(String inicio, String fin) {

        if (inicio != null && fin != null && !inicio.isEmpty() && !fin.isEmpty()) {
            return reservaRepository.findByFechaEntradaBetween(
                    LocalDate.parse(inicio),
                    LocalDate.parse(fin)
            );
        }

        return reservaRepository.findAll();
    }

    private void iniciarPdf(HttpServletResponse response, String nombreArchivo) {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=" + nombreArchivo);
    }

    private void titulo(Document document, String texto) throws DocumentException {
        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                20,
                new Color(31, 122, 224)
        );

        Paragraph titulo = new Paragraph(texto, font);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(10);
        document.add(titulo);
    }

    private void subtitulo(Document document, String inicio, String fin) throws DocumentException {

        String rango = (inicio != null && fin != null && !inicio.isEmpty() && !fin.isEmpty())
                ? inicio + " al " + fin
                : "Todas las fechas";

        Paragraph subtitulo = new Paragraph(
                "Reporte generado: " + LocalDateTime.now()
                        + "\nRango de fechas: " + rango,
                FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY)
        );

        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingAfter(20);
        document.add(subtitulo);
    }

    private void resumen(Document document, String texto) throws DocumentException {
        Paragraph resumen = new Paragraph(
                texto,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK)
        );

        resumen.setSpacingAfter(15);
        document.add(resumen);
    }

    private void header(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(
                new Phrase(texto, FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        10,
                        Color.WHITE
                ))
        );

        celda.setBackgroundColor(new Color(31, 122, 224));
        celda.setPadding(8);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.addCell(celda);
    }

    private void cell(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(
                new Phrase(texto, FontFactory.getFont(
                        FontFactory.HELVETICA,
                        9,
                        Color.BLACK
                ))
        );

        celda.setPadding(7);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.addCell(celda);
    }

    private void pie(Document document) throws DocumentException {
        Paragraph pie = new Paragraph(
                "\nSistema Hotel MAKA - Reporte generado automáticamente.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY)
        );

        pie.setAlignment(Element.ALIGN_RIGHT);
        document.add(pie);
    }
}