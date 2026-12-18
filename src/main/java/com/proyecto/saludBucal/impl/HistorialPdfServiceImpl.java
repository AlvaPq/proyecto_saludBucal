
package com.proyecto.saludBucal.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.proyecto.saludBucal.entity.Atencion;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.AtencionRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.HistorialPdfService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialPdfServiceImpl implements HistorialPdfService {

    private final AtencionRepository atencionRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public byte[] generarHistorialPdf(Integer pacienteId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getRol() != Rol.ODONTOLOGO
                || usuario.getOdontologo() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo un odontologo autorizado puede descargar historiales");
        }
        List<Atencion> atenciones = atencionRepository
                .findByPaciente_IdAndCita_Odontologo_IdOrderByFechaDescIdDesc(
                        pacienteId, usuario.getOdontologo().getId());
        if (atenciones.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No existen atenciones autorizadas para este paciente");
        }
        try (PDDocument documento = new PDDocument();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            var fuenteTitulo =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            var fuenteTexto =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            Atencion primera = atenciones.get(0);
            PDPage pagina = new PDPage();
            documento.addPage(pagina);
            PDPageContentStream contenido =
                    new PDPageContentStream(documento, pagina);

            try {
                escribirEncabezado(
                        contenido, fuenteTitulo, fuenteTexto, primera);

                int y = 595;

                for (Atencion atencion : atenciones) {

                    List<String> diagnostico = dividirTexto(
                            "Diagnostico: " + atencion.getDiagnostico(),
                            fuenteTexto, 11, 495);
                    List<String> tratamiento = dividirTexto(
                            "Tratamiento: " + atencion.getTratamiento(),
                            fuenteTexto, 11, 495);
                    int espacioNecesario =
                            20 + (diagnostico.size() * 14)
                            + 10 + (tratamiento.size() * 14) + 20;
                    if (y - espacioNecesario < 60) {

                        contenido.close();
                        pagina = new PDPage();
                        documento.addPage(pagina);
                        contenido = new PDPageContentStream(
                                documento, pagina);
                        escribirEncabezado(
                                contenido, fuenteTitulo, fuenteTexto, primera);
                        y = 595;
                    }
                    escribirLinea(contenido, fuenteTitulo, 12,
                            50, y, "Fecha: " + atencion.getFecha());
                    y -= 20;
                    for (String linea : diagnostico) {
                        escribirLinea(contenido, fuenteTexto, 11,
                                50, y, linea);
                        y -= 14;}
                    y -= 10;

                    for (String linea : tratamiento) {
                        escribirLinea(contenido, fuenteTexto, 11,
                                50, y, linea);
                        y -= 14;
                    }

                    y -= 20;
                }

            } finally {
                contenido.close();
            }

            documento.save(salida);

            return salida.toByteArray();

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al generar el historial PDF", e);
        }
    }

    private void escribirEncabezado(
            PDPageContentStream contenido,
            PDType1Font fuenteTitulo,
            PDType1Font fuenteTexto,
            Atencion primera) throws IOException {

        escribirLinea(contenido, fuenteTitulo, 18,
                50, 750, "HISTORIAL ODONTOLOGICO");

        escribirLinea(contenido, fuenteTexto, 12,
                50, 710,
                "Paciente: " + primera.getPaciente().getNombre()
                + " " + primera.getPaciente().getApellidos());

        escribirLinea(contenido, fuenteTexto, 12,
                50, 690,
                "DNI: " + primera.getPaciente().getDni());

        escribirLinea(contenido, fuenteTexto, 12,
                50, 670,
                "Edad: " + primera.getPaciente().getEdad());

        escribirLinea(contenido, fuenteTitulo, 13,
                50, 625, "ATENCIONES REGISTRADAS");
    }

    private void escribirLinea(
            PDPageContentStream contenido,
            PDType1Font fuente,
            int tamano,
            int x,
            int y,
            String texto) throws IOException {
        contenido.beginText();
        contenido.setFont(fuente, tamano);
        contenido.newLineAtOffset(x, y);
        contenido.showText(limpiarTexto(texto));
        contenido.endText();
    }

    private List<String> dividirTexto(
            String texto,
            PDType1Font fuente,
            int tamano,
            float anchoMaximo) throws IOException {

        List<String> lineas = new ArrayList<>();

        String textoLimpio = limpiarTexto(texto);
        String[] palabras = textoLimpio.split("\\s+");
        StringBuilder lineaActual = new StringBuilder();

        for (String palabra : palabras) {

            String prueba = lineaActual.length() == 0
                    ? palabra
                    : lineaActual + " " + palabra;

            float ancho = fuente.getStringWidth(prueba)
                    / 1000 * tamano;

            if (ancho > anchoMaximo && lineaActual.length() > 0) {
                lineas.add(lineaActual.toString());
                lineaActual = new StringBuilder(palabra);
            } else {
                lineaActual = new StringBuilder(prueba);
            }
        }

        if (lineaActual.length() > 0) {
            lineas.add(lineaActual.toString());
        }
        return lineas;
    }
    private String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^\\x20-\\x7E]", " ");
    }
}
