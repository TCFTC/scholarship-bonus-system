package com.yb.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.yb.entity.ExamScoreEntity;
import com.yb.util.PdfChineseFontProvider;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 学生成绩单 PDF 生成
 */
@Component
public class StudentTranscriptPdfBuilder {

    @Autowired
    private PdfChineseFontProvider fontProvider;

    public byte[] build(String studentNo, String studentName, String department, String className,
            List<ExamScoreEntity> scores, Double classAverage, Integer rank, Integer totalStudents, Double stdDev)
            throws DocumentException, IOException {

        Font titleFont = fontProvider.font(18, Font.BOLD);
        Font sectionFont = fontProvider.font(12, Font.BOLD);
        Font normalFont = fontProvider.font(10, Font.NORMAL);
        Font headerFont = fontProvider.font(10, Font.BOLD);

        List<Double> numericScores = new ArrayList<>();
        for (ExamScoreEntity e : scores) {
            Double num = parseScore(e.getScore());
            if (num != null) {
                numericScores.add(num);
            }
        }
        double avg = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double max = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double min = numericScores.isEmpty() ? 0
                : numericScores.stream().mapToDouble(Double::doubleValue).min().orElse(0);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 48, 48, 54, 48);
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new TranscriptPdfPageEvent(
                    fontProvider.getBaseFont(), studentNo, studentName));
            document.open();

            Paragraph title = new Paragraph("学生成绩单", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(16f);
            document.add(title);

            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setWidths(new float[] { 1.2f, 3.8f });
            addInfoRow(info, "学号", studentNo, normalFont, headerFont);
            addInfoRow(info, "姓名", studentName, normalFont, headerFont);
            addInfoRow(info, "院系", StringUtils.defaultString(department, "—"), normalFont, headerFont);
            addInfoRow(info, "班级", StringUtils.defaultString(className, "—"), normalFont, headerFont);
            info.setSpacingAfter(12f);
            document.add(info);

            document.add(new Paragraph("各科成绩", sectionFont));

            PdfPTable grades = new PdfPTable(4);
            grades.setWidthPercentage(100);
            grades.setWidths(new float[] { 0.8f, 2.5f, 1.2f, 2.5f });
            grades.setSpacingBefore(6f);
            addHeaderCell(grades, "序号", headerFont);
            addHeaderCell(grades, "科目", headerFont);
            addHeaderCell(grades, "成绩", headerFont);
            addHeaderCell(grades, "备注", headerFont);

            int idx = 1;
            for (ExamScoreEntity e : scores) {
                addBodyCell(grades, String.valueOf(idx++), normalFont, Element.ALIGN_CENTER);
                addBodyCell(grades, StringUtils.defaultString(e.getSubject(), ""), normalFont, Element.ALIGN_LEFT);
                addBodyCell(grades, StringUtils.defaultString(e.getScore(), "—"), normalFont, Element.ALIGN_CENTER);
                addBodyCell(grades, StringUtils.defaultString(e.getRemark(), ""), normalFont, Element.ALIGN_LEFT);
            }
            grades.setSpacingAfter(14f);
            document.add(grades);

            document.add(new Paragraph("统计摘要", sectionFont));
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(100);
            summary.setWidths(new float[] { 1.5f, 3.5f });
            summary.setSpacingBefore(6f);
            addInfoRow(summary, "科目数", String.valueOf(numericScores.size()), normalFont, headerFont);
            addInfoRow(summary, "平均分", String.format("%.1f", avg), normalFont, headerFont);
            addInfoRow(summary, "最高分", String.format("%.1f", max), normalFont, headerFont);
            addInfoRow(summary, "最低分", String.format("%.1f", min), normalFont, headerFont);
            if (classAverage != null && rank != null && totalStudents != null) {
                addInfoRow(summary, "班级平均分", String.format("%.1f", classAverage), normalFont, headerFont);
                addInfoRow(summary, "班级排名", rank + " / " + totalStudents, normalFont, headerFont);
                if (stdDev != null) {
                    addInfoRow(summary, "班级成绩标准差", String.format("%.1f", stdDev), normalFont, headerFont);
                }
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            addInfoRow(summary, "导出时间", sdf.format(new Date()), normalFont, headerFont);
            document.add(summary);

            document.close();
            return out.toByteArray();
        }
    }

    private static void addInfoRow(PdfPTable table, String label, String value, Font valueFont, Font labelFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBackgroundColor(new Color(245, 247, 250));
        labelCell.setPadding(6f);
        table.addCell(labelCell);
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setPadding(6f);
        table.addCell(valueCell);
    }

    private static void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(102, 126, 234));
        cell.setPhrase(new Phrase(text, new Font(font.getBaseFont(), font.getSize(), Font.BOLD, Color.WHITE)));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private static void addBodyCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private static class TranscriptPdfPageEvent extends PdfPageEventHelper {
        private final BaseFont baseFont;
        private final String studentNo;
        private final String studentName;

        TranscriptPdfPageEvent(BaseFont baseFont, String studentNo, String studentName) {
            this.baseFont = baseFont;
            this.studentNo = studentNo;
            this.studentName = studentName;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContentUnder();
            float pageWidth = document.getPageSize().getWidth();
            float pageHeight = document.getPageSize().getHeight();

            canvas.saveState();
            PdfGState gs = new PdfGState();
            gs.setFillOpacity(0.12f);
            canvas.setGState(gs);
            canvas.beginText();
            canvas.setFontAndSize(baseFont, 52);
            canvas.showTextAligned(Element.ALIGN_CENTER, "奖助学金管理系统", pageWidth / 2, pageHeight / 2, 45);
            canvas.endText();
            canvas.restoreState();

            PdfContentByte over = writer.getDirectContent();
            over.beginText();
            over.setFontAndSize(baseFont, 9);
            String header = "校园奖助学金管理系统 · 学生成绩单";
            over.showTextAligned(Element.ALIGN_LEFT, header, document.leftMargin(), pageHeight - 36, 0);
            String footer = studentName + "（" + studentNo + "）  第 " + writer.getPageNumber() + " 页";
            over.showTextAligned(Element.ALIGN_CENTER, footer, pageWidth / 2, 28, 0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            over.showTextAligned(Element.ALIGN_RIGHT, sdf.format(new Date()), pageWidth - document.rightMargin(), 28, 0);
            over.endText();
        }
    }

    private static Double parseScore(String scoreStr) {
        if (StringUtils.isBlank(scoreStr)) {
            return null;
        }
        try {
            return Double.parseDouble(scoreStr.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
