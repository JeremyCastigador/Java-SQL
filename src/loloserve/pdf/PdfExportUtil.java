package loloserve.pdf;

import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.util.regex.Pattern;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * Exports the <strong>currently visible (filtered)</strong> JTable rows to PDF (iText 5).
 * Path: LoloServe/src/loloserve/pdf/PdfExportUtil.java
 */
public final class PdfExportUtil {

    private PdfExportUtil() {
    }

    /**
     * Prompts for save path and writes PDF using only view indices (respects table filter).
     */
    public static void exportFilteredTable(Component parent, JTable table, String title) {
        if (table == null || table.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Nothing to export.", "PDF", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save PDF");
        fc.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        try {
            writeTablePdf(table, title, f);
            JOptionPane.showMessageDialog(parent, "Exported to:\n" + f.getAbsolutePath(), "PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Export failed: " + ex.getMessage(), "PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void writeTablePdf(JTable table, String title, File file) throws DocumentException, java.io.IOException {
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.DARK_GRAY);
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK);

        doc.add(new Paragraph(title, titleFont));
        doc.add(new Paragraph(" "));

        int cols = table.getColumnCount();
        int viewRows = table.getRowCount();
        PdfPTable pdfTable = new PdfPTable(cols);
        pdfTable.setWidthPercentage(100);
        pdfTable.setSpacingBefore(4f);

        for (int c = 0; c < cols; c++) {
            PdfPCell hc = new PdfPCell(new Phrase(table.getColumnName(c), headFont));
            hc.setBackgroundColor(new BaseColor(44, 62, 80));
            hc.setHorizontalAlignment(Element.ALIGN_CENTER);
            hc.setPadding(4);
            pdfTable.addCell(hc);
        }

        for (int vr = 0; vr < viewRows; vr++) {
            for (int c = 0; c < cols; c++) {
                Object val = table.getValueAt(vr, c);
                String text = val != null ? val.toString() : "";
                PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
                cell.setPadding(3);
                pdfTable.addCell(cell);
            }
        }

        doc.add(pdfTable);
        doc.close();
    }

    /** Apply row filter: text matches any column (regex-safe literal). */
    public static void applyGlobalFilter(JTable table, String text) {
        RowSorter<? extends TableModel> rs = table.getRowSorter();
        if (!(rs instanceof javax.swing.table.TableRowSorter<?> sorter)) {
            return;
        }
        String t = text != null ? text.trim() : "";
        if (t.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        String pattern = "(?i)" + Pattern.quote(t);
        sorter.setRowFilter(javax.swing.RowFilter.regexFilter(pattern));
    }
}
