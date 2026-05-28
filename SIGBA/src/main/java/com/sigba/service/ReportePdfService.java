package com.sigba.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportePdfService {

    private static final Color HEADER_COLOR = new Color(41, 128, 185);  // Azul profesional
    private static final Color ALTERNATE_ROW_COLOR = new Color(236, 240, 241);  // Gris claro
    private static final Color TEXT_COLOR = new Color(44, 62, 80);  // Gris oscuro
    private static final Color ACCENT_COLOR = new Color(52, 152, 219);  // Azul claro
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void exportarPrestamosAPdf(List<Prestamo> prestamos, HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();
        addHeader(document, "REPORTE DE PRÉSTAMOS");
        addFooter(document);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100f);
        table.setWidths(new float[]{1f, 3.5f, 3.5f, 2f, 2f, 1.5f, 1.5f});
        table.setSpacingBefore(15);
        table.setSpacingAfter(15);

        writePrestamoTableHeader(table);
        writePrestamoTableData(table, prestamos);

        document.add(table);
        document.close();
    }

    public void exportarLibrosPdf(List<Libro> libros, HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();
        addHeader(document, "REPORTE DE LIBROS MÁS PRESTADOS");
        addFooter(document);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100f);
        table.setWidths(new float[]{1f, 3.5f, 2.5f, 1.5f, 1.5f});
        table.setSpacingBefore(15);
        table.setSpacingAfter(15);

        writeLibrosTableHeader(table);
        writeLibrosTableData(table, libros);

        document.add(table);
        document.close();
    }

    private void addHeader(Document document, String titulo) throws com.lowagie.text.DocumentException {
        // Subtítulo
        Font fontSubtitle = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
        Paragraph subtitle = new Paragraph("Sistema de Gestión Bibliográfica Académica - SIGBA", fontSubtitle);
        subtitle.setAlignment(Paragraph.ALIGN_CENTER);
        subtitle.setSpacingAfter(10);
        document.add(subtitle);

        // Título principal
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, HEADER_COLOR);
        Paragraph titulo_p = new Paragraph(titulo, fontTitulo);
        titulo_p.setAlignment(Paragraph.ALIGN_CENTER);
        titulo_p.setSpacingAfter(5);
        document.add(titulo_p);

        // Línea separadora
        PdfPTable separador = new PdfPTable(1);
        separador.setWidthPercentage(100f);
        PdfPCell cellSep = new PdfPCell();
        cellSep.setBorderColor(ACCENT_COLOR);
        cellSep.setBorderWidth(2f);
        cellSep.setPadding(2);
        cellSep.setColspan(1);
        separador.addCell(cellSep);
        document.add(separador);

        // Fecha de generación
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm:ss");
        Font fontDate = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
        Paragraph fecha = new Paragraph("Generado: " + LocalDateTime.now().format(fmt), fontDate);
        fecha.setAlignment(Paragraph.ALIGN_RIGHT);
        fecha.setSpacingAfter(15);
        document.add(fecha);
    }

    private void addFooter(Document document) throws com.lowagie.text.DocumentException {
        // Nota al pie
        Font fontFooter = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);
        Paragraph footer = new Paragraph(
            "Este documento es un reporte generado automáticamente por SIGBA. Para información adicional, " +
            "contacte al administrador del sistema.",
            fontFooter
        );
        footer.setAlignment(Paragraph.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
    }

    private void writePrestamoTableHeader(PdfPTable table) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        String[] headers = {"ID", "Libro", "Usuario", "Prestado", "Devolución", "Estado", "Multa"};

        for (String h : headers) {
            PdfPCell cell = createHeaderCell(h, font);
            table.addCell(cell);
        }
    }

    private void writePrestamoTableData(PdfPTable table, List<Prestamo> prestamos) {
        Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 9, TEXT_COLOR);
        Font fontRed = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(231, 76, 60));
        Font fontGreen = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(46, 139, 87));

        boolean alternateRow = false;
        for (Prestamo p : prestamos) {
            Color bgColor = alternateRow ? ALTERNATE_ROW_COLOR : Color.WHITE;

            PdfPCell cell1 = createDataCell(String.valueOf(p.getId()), fontNormal, bgColor);
            PdfPCell cell2 = createDataCell(p.getEjemplar().getLibro().getTitulo(), fontNormal, bgColor);
            PdfPCell cell3 = createDataCell(
                p.getUsuario().getNombre() + " (" + p.getUsuario().getIdentificacion() + ")",
                fontNormal, bgColor
            );
            PdfPCell cell4 = createDataCell(p.getFechaPrestamo().format(dateFormatter), fontNormal, bgColor);
            PdfPCell cell5 = createDataCell(p.getFechaDevolucionEsperada().format(dateFormatter), fontNormal, bgColor);

            Font stateFont;
            String stateText = p.getEstado();
            if ("VENCIDO".equals(p.getEstado())) {
                stateFont = fontRed;
            } else if ("ACTIVO".equals(p.getEstado())) {
                stateFont = fontGreen;
            } else {
                stateFont = fontNormal;
            }
            PdfPCell cell6 = createDataCell(stateText, stateFont, bgColor);

            Font multyFont = p.getMulta() > 0 ? fontRed : fontNormal;
            PdfPCell cell7 = createDataCell(
                p.getMulta() > 0 ? "$" + String.format("%.2f", p.getMulta()) : "-",
                multyFont, bgColor
            );
            cell7.setHorizontalAlignment(PdfPCell.ALIGN_RIGHT);

            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);
            table.addCell(cell4);
            table.addCell(cell5);
            table.addCell(cell6);
            table.addCell(cell7);

            alternateRow = !alternateRow;
        }
    }

    private void writeLibrosTableHeader(PdfPTable table) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        String[] headers = {"ID", "Título", "Autor", "Disponibles", "Total"};

        for (String h : headers) {
            PdfPCell cell = createHeaderCell(h, font);
            table.addCell(cell);
        }
    }

    private void writeLibrosTableData(PdfPTable table, List<Libro> libros) {
        Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 9, TEXT_COLOR);
        Font fontOrange = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(230, 126, 34));

        boolean alternateRow = false;
        for (Libro l : libros) {
            Color bgColor = alternateRow ? ALTERNATE_ROW_COLOR : Color.WHITE;

            PdfPCell cell1 = createDataCell(String.valueOf(l.getId()), fontNormal, bgColor);
            PdfPCell cell2 = createDataCell(l.getTitulo(), fontNormal, bgColor);
            PdfPCell cell3 = createDataCell(l.getAutor() != null ? l.getAutor().getNombre() : "-", fontNormal, bgColor);

            Font availFont = l.getCantidadDisponible() == 0 ? fontOrange : fontNormal;
            PdfPCell cell4 = createDataCell(String.valueOf(l.getCantidadDisponible()), availFont, bgColor);
            cell4.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);

            PdfPCell cell5 = createDataCell(String.valueOf(l.getCantidadTotal()), fontNormal, bgColor);
            cell5.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);

            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);
            table.addCell(cell4);
            table.addCell(cell5);

            alternateRow = !alternateRow;
        }
    }

    private PdfPCell createHeaderCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(HEADER_COLOR);
        cell.setPadding(12);
        cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(ACCENT_COLOR);
        cell.setBorderWidth(2f);
        return cell;
    }

    private PdfPCell createDataCell(String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(8);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBorderColorBottom(new Color(189, 195, 199));
        cell.setBorderWidthBottom(0.5f);
        return cell;
    }
}
