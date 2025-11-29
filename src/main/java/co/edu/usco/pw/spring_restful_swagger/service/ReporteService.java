package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Cita;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio que genera reportes PDF (historial de pacientes, citas completadas e
 * ingresos por servicios) usando plantillas JRXML ubicadas en
 * {@code src/main/resources/reports/}.
 */
@Service
public class ReporteService {

    /**
     * Genera un PDF con el historial médico del paciente, incluyendo datos
     * personales y todas sus citas.
     *
     * @param paciente el usuario paciente para el cual generar el reporte
     * @param historialCitas lista de citas del paciente
     * @return arreglo de bytes con el contenido del PDF generado
     * @throws JRException si ocurre un error al compilar o generar el reporte
     */
    public byte[] generarReporteHistorialPaciente(Usuario paciente, List<Cita> historialCitas) throws JRException {
        // Cargar plantilla JRXML
        InputStream reportStream = getClass().getResourceAsStream("/reports/historial_paciente.jrxml");
        if (reportStream == null) {
            throw new RuntimeException("No se encontró la plantilla del reporte");
        }

        // Compilar el reporte
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // Preparar datos para el reporte
        List<Map<String, Object>> citasData = historialCitas.stream()
                .map(cita -> {
                    Map<String, Object> citaMap = new HashMap<>();
                    citaMap.put("fecha", cita.getFecha() != null ? 
                        cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-");
                    citaMap.put("hora", cita.getHora() != null ? 
                        cita.getHora().format(DateTimeFormatter.ofPattern("hh:mm a")) : "-");
                    citaMap.put("doctor", cita.getDoctor() != null ? 
                        cita.getDoctor().getNombreCompleto() : "Doctor no asignado");
                    citaMap.put("servicios", cita.getServicios() != null && !cita.getServicios().isEmpty() ?
                        cita.getServicios().stream()
                            .map(cs -> cs.getServicio().getNombre())
                            .collect(Collectors.joining(", ")) : "Sin servicios");
                    citaMap.put("estado", cita.getEstado() != null ? cita.getEstado().toString() : "N/D");
                    citaMap.put("motivo", cita.getMotivo() != null ? cita.getMotivo() : "-");
                    citaMap.put("observaciones", cita.getObservaciones() != null ? cita.getObservaciones() : "-");
                    return citaMap;
                })
                .collect(Collectors.toList());

        // Crear datasource
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(citasData);

        // Parámetros del reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("nombrePaciente", paciente.getNombreCompleto());
        parameters.put("documentoPaciente", paciente.getDetallePaciente() != null ? 
            paciente.getDetallePaciente().getDocumentoIdentidad() : "N/D");
        parameters.put("emailPaciente", paciente.getDetallePaciente() != null ? 
            paciente.getDetallePaciente().getEmail() : "N/D");
        parameters.put("telefonoPaciente", paciente.getDetallePaciente() != null ? 
            paciente.getDetallePaciente().getTelefono() : "N/D");
        parameters.put("tipoSangre", paciente.getDetallePaciente() != null ? 
            paciente.getDetallePaciente().getTipoSangre() : "N/D");
        parameters.put("eps", paciente.getDetallePaciente() != null ? 
            paciente.getDetallePaciente().getEps() : "N/D");
        parameters.put("fechaGeneracion", LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        parameters.put("totalCitas", historialCitas.size());

        // Generar el reporte
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // Exportar a PDF
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

    /**
     * Genera un PDF con todas las citas completadas, listando fecha, hora,
     * paciente, doctor, servicios y motivo.
     *
     * @param citasCompletadas lista de citas con estado COMPLETADA
     * @return arreglo de bytes con el contenido del PDF generado
     * @throws JRException si ocurre un error al compilar o generar el reporte
     */
    public byte[] generarReporteCitasCompletadas(List<Cita> citasCompletadas) throws JRException {
        // Cargar plantilla JRXML
        InputStream reportStream = getClass().getResourceAsStream("/reports/citas_completadas.jrxml");
        if (reportStream == null) {
            throw new RuntimeException("No se encontró la plantilla del reporte de citas completadas");
        }

        // Compilar el reporte
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // Preparar datos para el reporte
        List<Map<String, Object>> citasData = citasCompletadas.stream()
                .map(cita -> {
                    Map<String, Object> citaMap = new HashMap<>();
                    citaMap.put("fecha", cita.getFecha() != null ? 
                        cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-");
                    citaMap.put("hora", cita.getHora() != null ? 
                        cita.getHora().format(DateTimeFormatter.ofPattern("hh:mm a")) : "-");
                    citaMap.put("paciente", cita.getPaciente() != null ? 
                        cita.getPaciente().getNombreCompleto() : "Paciente no asignado");
                    citaMap.put("doctor", cita.getDoctor() != null ? 
                        cita.getDoctor().getNombreCompleto() : "Doctor no asignado");
                    citaMap.put("servicios", cita.getServicios() != null && !cita.getServicios().isEmpty() ?
                        cita.getServicios().stream()
                            .map(cs -> cs.getServicio().getNombre())
                            .collect(Collectors.joining(", ")) : "Sin servicios");
                    citaMap.put("motivo", cita.getMotivo() != null ? cita.getMotivo() : "-");
                    return citaMap;
                })
                .collect(Collectors.toList());

        // Crear datasource
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(citasData);

        // Parámetros del reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("fechaGeneracion", LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        parameters.put("totalCitas", citasCompletadas.size());

        // Generar el reporte
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // Exportar a PDF
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

    /**
     * Genera un PDF con estadísticas de ingresos por servicio a partir de las
     * citas completadas.
     *
     * @param citasCompletadas lista de citas con estado COMPLETADA para analizar
     * @return arreglo de bytes con el contenido del PDF generado
     * @throws JRException si ocurre un error al compilar o generar el reporte
     */
    public byte[] generarReporteIngresosServicios(List<Cita> citasCompletadas) throws JRException {
        // Cargar plantilla JRXML
        InputStream reportStream = getClass().getResourceAsStream("/reports/servicios_ingresos.jrxml");
        if (reportStream == null) {
            throw new RuntimeException("No se encontró la plantilla del reporte de servicios");
        }

        // Compilar el reporte
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // Preparar datos: contar servicios y calcular ingresos
        Map<String, Map<String, Object>> serviciosMap = new HashMap<>();
        
        for (Cita cita : citasCompletadas) {
            if (cita.getServicios() != null && !cita.getServicios().isEmpty()) {
                for (var citaServicio : cita.getServicios()) {
                    String nombreServicio = citaServicio.getServicio().getNombre();
                    double precio = citaServicio.getServicio().getPrecio();
                    
                    serviciosMap.computeIfAbsent(nombreServicio, k -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("nombreServicio", nombreServicio);
                        data.put("cantidadVeces", 0);
                        data.put("precioUnitario", precio);
                        data.put("ingresoGenerado", 0.0);
                        return data;
                    });
                    
                    Map<String, Object> servicioData = serviciosMap.get(nombreServicio);
                    int cantidad = (int) servicioData.get("cantidadVeces") + 1;
                    servicioData.put("cantidadVeces", cantidad);
                    servicioData.put("ingresoGenerado", cantidad * precio);
                }
            }
        }

        // Convertir a lista y ordenar por ingreso descendente
        List<Map<String, Object>> serviciosData = new ArrayList<>(serviciosMap.values());
        serviciosData.sort((a, b) -> 
            Double.compare((Double) b.get("ingresoGenerado"), (Double) a.get("ingresoGenerado"))
        );

        // Calcular totales
        int totalServicios = serviciosData.stream()
            .mapToInt(s -> (Integer) s.get("cantidadVeces"))
            .sum();
        
        double ingresoTotal = serviciosData.stream()
            .mapToDouble(s -> (Double) s.get("ingresoGenerado"))
            .sum();

        // Crear datasource
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(serviciosData);

        // Parámetros del reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("fechaGeneracion", LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        parameters.put("totalServicios", totalServicios);
        parameters.put("ingresoTotal", ingresoTotal);

        // Generar el reporte
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // Exportar a PDF
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
}
