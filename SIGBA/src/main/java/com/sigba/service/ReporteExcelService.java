package com.sigba.service;

import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReporteExcelService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void exportarLibrosAExcel(List<Libro> libros, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=libros_" + System.currentTimeMillis() + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook(); ServletOutputStream outputStream = response.getOutputStream()) {
            Sheet sheet = workbook.createSheet("Libros");

            CellStyle headerStyle = crearHeaderStyle(workbook);
            CellStyle titleStyle = crearTitleStyle(workbook);
            CellStyle subtitleStyle = crearSubtitleStyle(workbook);
            CellStyle textStyle = crearTextStyle(workbook);
            CellStyle integerStyle = crearIntegerStyle(workbook);
            CellStyle decimalStyle = crearDecimalStyle(workbook);
            CellStyle summaryTitleStyle = crearSummaryTitleStyle(workbook);
            CellStyle summaryLabelStyle = crearSummaryLabelStyle(workbook);
            CellStyle summaryValueStyle = crearSummaryValueStyle(workbook);

            int rowIndex = 0;
            Row titleRow = sheet.createRow(rowIndex++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("SISTEMA DE GESTIÓN BIBLIOGRÁFICA ACADÉMICA - SIGBA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            Row subtitleRow = sheet.createRow(rowIndex++);
            Cell subtitleCell = subtitleRow.createCell(0);
            subtitleCell.setCellValue("Reporte de Stock Disponible");
            subtitleCell.setCellStyle(subtitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));

            Row dateRow = sheet.createRow(rowIndex++);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Fecha: " + java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            dateCell.setCellStyle(textStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 7));

            rowIndex++;

            Row headerRow = sheet.createRow(rowIndex++);
            String[] headers = {"ID", "Título", "Autor", "ISBN", "Categoría", "Disponibles", "Total", "Calificación"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            sheet.createFreezePane(0, rowIndex);

            boolean even = true;
            for (Libro libro : libros) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(libro.getId());
                row.getCell(0).setCellStyle(integerStyle);
                row.createCell(1).setCellValue(limpiarTexto(libro.getTitulo()));
                row.getCell(1).setCellStyle(textStyle);
                row.createCell(2).setCellValue(limpiarTexto(libro.getAutor() != null ? libro.getAutor().getNombre() : "-"));
                row.getCell(2).setCellStyle(textStyle);
                row.createCell(3).setCellValue(limpiarTexto(libro.getIsbn() != null ? libro.getIsbn() : "-"));
                row.getCell(3).setCellStyle(textStyle);
                row.createCell(4).setCellValue(limpiarTexto(libro.getCategoria() != null ? libro.getCategoria().getNombre() : "-"));
                row.getCell(4).setCellStyle(textStyle);
                row.createCell(5).setCellValue(libro.getCantidadDisponible());
                row.getCell(5).setCellStyle(integerStyle);
                row.createCell(6).setCellValue(libro.getCantidadTotal());
                row.getCell(6).setCellStyle(integerStyle);
                row.createCell(7).setCellValue(libro.getCalificacionPromedio() != null ? libro.getCalificacionPromedio() : 0.0);
                row.getCell(7).setCellStyle(decimalStyle);

                if (even) {
                    aplicarEstiloFilaAlternativa(row, workbook);
                }
                even = !even;
            }

            rowIndex++;
            Row summaryTitle = sheet.createRow(rowIndex++);
            Cell summaryCell = summaryTitle.createCell(0);
            summaryCell.setCellValue("RESUMEN");
            summaryCell.setCellStyle(summaryTitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 7));

            long totalLibros = libros.size();
            long totalEjemplares = libros.stream().mapToLong(Libro::getCantidadTotal).sum();
            long totalDisponibles = libros.stream().mapToLong(Libro::getCantidadDisponible).sum();

            crearFilaResumen(sheet, rowIndex++, "Total de Títulos", String.valueOf(totalLibros), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Total de Ejemplares", String.valueOf(totalEjemplares), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Ejemplares Disponibles", String.valueOf(totalDisponibles), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Ejemplares Prestados", String.valueOf(totalEjemplares - totalDisponibles), summaryLabelStyle, summaryValueStyle);

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            outputStream.flush();
        }
    }

    public void exportarPrestamosAExcel(List<Prestamo> prestamos, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=prestamos_" + System.currentTimeMillis() + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook(); ServletOutputStream outputStream = response.getOutputStream()) {
            Sheet sheet = workbook.createSheet("Préstamos");

            CellStyle headerStyle = crearHeaderStyle(workbook);
            CellStyle titleStyle = crearTitleStyle(workbook);
            CellStyle subtitleStyle = crearSubtitleStyle(workbook);
            CellStyle textStyle = crearTextStyle(workbook);
            CellStyle integerStyle = crearIntegerStyle(workbook);
            CellStyle decimalStyle = crearDecimalStyle(workbook);
            CellStyle currencyStyle = crearCurrencyStyle(workbook);
            CellStyle summaryTitleStyle = crearSummaryTitleStyle(workbook);
            CellStyle summaryLabelStyle = crearSummaryLabelStyle(workbook);
            CellStyle summaryValueStyle = crearSummaryValueStyle(workbook);

            int rowIndex = 0;
            Row titleRow = sheet.createRow(rowIndex++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("SISTEMA DE GESTIÓN BIBLIOGRÁFICA ACADÉMICA - SIGBA");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            Row subtitleRow = sheet.createRow(rowIndex++);
            Cell subtitleCell = subtitleRow.createCell(0);
            subtitleCell.setCellValue("Reporte de Préstamos");
            subtitleCell.setCellStyle(subtitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));

            Row dateRow = sheet.createRow(rowIndex++);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Fecha: " + java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            dateCell.setCellStyle(textStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 7));

            rowIndex++;

            Row headerRow = sheet.createRow(rowIndex++);
            String[] headers = {"ID", "Libro", "Usuario", "Identificación", "Fecha Préstamo", "Fecha Vencimiento", "Estado", "Multa"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            sheet.createFreezePane(0, rowIndex);

            boolean even = true;
            long totalMultas = 0;
            long prestamosVencidos = 0;

            for (Prestamo prestamo : prestamos) {
                String estado = prestamo.getEstado();
                if ("VENCIDO".equals(estado)) {
                    prestamosVencidos++;
                }
                if (prestamo.getMulta() != null && prestamo.getMulta() > 0) {
                    totalMultas += prestamo.getMulta().longValue();
                }

                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(prestamo.getId());
                row.getCell(0).setCellStyle(integerStyle);
                row.createCell(1).setCellValue(limpiarTexto(prestamo.getEjemplar().getLibro().getTitulo()));
                row.getCell(1).setCellStyle(textStyle);
                row.createCell(2).setCellValue(limpiarTexto(prestamo.getUsuario().getNombre()));
                row.getCell(2).setCellStyle(textStyle);
                row.createCell(3).setCellValue(limpiarTexto(prestamo.getUsuario().getIdentificacion()));
                row.getCell(3).setCellStyle(textStyle);
                row.createCell(4).setCellValue(prestamo.getFechaPrestamo().format(DATE_FORMATTER));
                row.getCell(4).setCellStyle(textStyle);
                row.createCell(5).setCellValue(prestamo.getFechaDevolucionEsperada().format(DATE_FORMATTER));
                row.getCell(5).setCellStyle(textStyle);
                row.createCell(6).setCellValue(estado);
                row.getCell(6).setCellStyle(textStyle);
                row.createCell(7).setCellValue(prestamo.getMulta() != null ? prestamo.getMulta().doubleValue() : 0.0);
                row.getCell(7).setCellStyle(currencyStyle);

                if (even) {
                    aplicarEstiloFilaAlternativa(row, workbook);
                }
                even = !even;
            }

            rowIndex++;
            Row summaryTitle = sheet.createRow(rowIndex++);
            Cell summaryCell = summaryTitle.createCell(0);
            summaryCell.setCellValue("RESUMEN");
            summaryCell.setCellStyle(summaryTitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 7));

            crearFilaResumen(sheet, rowIndex++, "Total de Préstamos", String.valueOf(prestamos.size()), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Préstamos Activos", String.valueOf(prestamos.stream().filter(p -> "ACTIVO".equals(p.getEstado())).count()), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Préstamos Vencidos", String.valueOf(prestamosVencidos), summaryLabelStyle, summaryValueStyle);
            crearFilaResumen(sheet, rowIndex++, "Multas Pendientes", "$" + totalMultas, summaryLabelStyle, summaryValueStyle);

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            outputStream.flush();
        }
    }

    private CellStyle crearHeaderStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle crearTitleStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        return style;
    }

    private CellStyle crearSubtitleStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        return style;
    }

    private CellStyle crearTextStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle crearIntegerStyle(Workbook workbook) {
        CellStyle style = crearTextStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle crearDecimalStyle(Workbook workbook) {
        CellStyle style = crearTextStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle crearCurrencyStyle(Workbook workbook) {
        CellStyle style = crearTextStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("$#,##0.00"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle crearSummaryTitleStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle crearSummaryLabelStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle crearSummaryValueStyle(Workbook workbook) {
        CellStyle style = crearTextStyle(workbook);
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private void aplicarEstiloFilaAlternativa(Row row, Workbook workbook) {
        CellStyle alternateStyle = workbook.createCellStyle();
        alternateStyle.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex());
        alternateStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        alternateStyle.setBorderBottom(BorderStyle.THIN);
        alternateStyle.setBorderTop(BorderStyle.THIN);
        alternateStyle.setBorderLeft(BorderStyle.THIN);
        alternateStyle.setBorderRight(BorderStyle.THIN);
        alternateStyle.setAlignment(HorizontalAlignment.LEFT);
        alternateStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null) {
                CellStyle current = cell.getCellStyle();
                if (current != null && current.getDataFormat() != 0) {
                    CellStyle combined = workbook.createCellStyle();
                    combined.cloneStyleFrom(current);
                    combined.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex());
                    combined.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    cell.setCellStyle(combined);
                } else {
                    cell.setCellStyle(alternateStyle);
                }
            }
        }
    }

    private void crearFilaResumen(Sheet sheet, int rowIndex, String nombre, String valor, CellStyle labelStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(nombre);
        labelCell.setCellStyle(labelStyle);

        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(valor);
        valueCell.setCellStyle(valueStyle);
    }

    private String limpiarTexto(String texto) {
        if (texto == null) {
            return "-";
        }
        return texto.replace("\t", " ").replace("\n", " ");
    }
}

