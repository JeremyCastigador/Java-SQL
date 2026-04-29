package loloserve.pdf;

import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;

import loloserve.model.DocumentType;
import loloserve.model.Resident;

/**
 * Generates "DRAFT" PDF documents for issued certificates and blotter reports.
 * Saves automatically to {@code C:\PDF}.
 */
public final class DraftDocumentPdfUtil {

    private static final String BARANGAY_NAME = "St. Juan";
    private static final String OUTPUT_DIR = "C:\\PDF";

    private DraftDocumentPdfUtil() {
    }

    public static void exportCertificateDraft(Component parent,
                                                Resident resident,
                                                DocumentType documentType,
                                                String purpose,
                                                LocalDate dateIssued,
                                                String staffName,
                                                int certificateId) throws Exception {
        if (resident == null || documentType == null || dateIssued == null) {
            throw new IllegalArgumentException("Missing required data for PDF generation.");
        }

        String filename = "CERTIFICATE_" + certificateId + ".pdf";
        File f = prepareOutputFile(filename);

        String residentName = safe(resident.getFullName());
        String address = safe(resident.getAddress());
        String gender = resident.getGender();
        String heShe = pronounHeShe(gender);

        Document doc = new Document(PageSize.LETTER, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(f)) {
            PdfWriter writer = PdfWriter.getInstance(doc, fos);
            doc.open();

            addDraftWatermark(writer, doc.getPageSize());

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            Paragraph barangay = new Paragraph(BARANGAY_NAME, headerFont);
            barangay.setAlignment(Element.ALIGN_CENTER);
            doc.add(barangay);

            Paragraph barangayLabel = new Paragraph("BARANGAY", subHeaderFont);
            barangayLabel.setAlignment(Element.ALIGN_CENTER);
            doc.add(barangayLabel);

            doc.add(new Paragraph(" "));

            Paragraph certNo = new Paragraph("CERTIFICATE NO.: CERTIFICATE_" + certificateId, smallFont);
            certNo.setAlignment(Element.ALIGN_CENTER);
            doc.add(certNo);

            doc.add(new Paragraph(" "));

            List<String> paragraphs = buildCertificateParagraphs(documentType.getDocumentName(),
                    residentName, address, heShe, purpose);

            for (String p : paragraphs) {
                doc.add(new Paragraph(p, bodyFont));
            }

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Issued on: " + dateIssued, smallFont));
            doc.add(new Paragraph("Signed: " + safe(staffName), smallFont));
            doc.close();
        } catch (DocumentException e) {
            throw e;
        }
    }

    public static void exportBlotterDraft(Component parent,
                                           Resident complainant,
                                           String respondentName,
                                           String complaint,
                                           LocalDate incidentStart,
                                           LocalDate incidentEnd,
                                           int blotterId,
                                           String staffName) throws Exception {
        if (complainant == null || incidentStart == null) {
            throw new IllegalArgumentException("Missing required data for PDF generation.");
        }

        String filename = "BLOTTER_" + blotterId + ".pdf";
        File f = prepareOutputFile(filename);

        Document doc = new Document(PageSize.LETTER, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(f)) {
            PdfWriter writer = PdfWriter.getInstance(doc, fos);
            doc.open();
            addDraftWatermark(writer, doc.getPageSize());

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            Paragraph barangay = new Paragraph(BARANGAY_NAME, headerFont);
            barangay.setAlignment(Element.ALIGN_CENTER);
            doc.add(barangay);

            Paragraph barangayLabel = new Paragraph("BARANGAY", subHeaderFont);
            barangayLabel.setAlignment(Element.ALIGN_CENTER);
            doc.add(barangayLabel);
            doc.add(new Paragraph(" "));

            Paragraph blotterTitle = new Paragraph("BLOTTER REPORT", subHeaderFont);
            blotterTitle.setAlignment(Element.ALIGN_CENTER);
            doc.add(blotterTitle);
            doc.add(new Paragraph(" "));

            Paragraph blotterNo = new Paragraph("BLOTTER NO.: BLOTTER_" + blotterId, smallFont);
            blotterNo.setAlignment(Element.ALIGN_CENTER);
            doc.add(blotterNo);
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Complainant: " + safe(complainant.getFullName()), bodyFont));
            doc.add(new Paragraph("Address: " + safe(complainant.getAddress()), bodyFont));
            doc.add(new Paragraph("Respondent: " + safe(respondentName), bodyFont));
            doc.add(new Paragraph(" ", bodyFont));

            if (incidentEnd != null) {
                doc.add(new Paragraph("Incident date: " + incidentStart + " to " + incidentEnd, bodyFont));
            } else {
                doc.add(new Paragraph("Incident date: " + incidentStart, bodyFont));
            }

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Complaint / Allegation:", bodyFont));
            doc.add(new Paragraph(safe(complaint), bodyFont));

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Filed on: " + LocalDate.now(), smallFont));
            doc.add(new Paragraph("Signed: " + safe(staffName), smallFont));

            doc.close();
        } catch (DocumentException e) {
            throw e;
        }
    }

    private static File prepareOutputFile(String filename) throws Exception {
        File dir = new File(OUTPUT_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Could not create output directory: " + OUTPUT_DIR);
        }
        return new File(dir, filename);
    }

    private static String pronounHeShe(String gender) {
        if (gender == null) {
            return "he/she";
        }
        String g = gender.trim().toLowerCase();
        if (g.equals("male")) {
            return "he";
        }
        if (g.equals("female")) {
            return "she";
        }
        return "he/she";
    }

    private static String safe(String s) {
        return s == null ? "" : s.replace("\n", " ").trim();
    }

    private static List<String> buildCertificateParagraphs(String docName,
                                                           String residentName,
                                                           String address,
                                                           String heShe,
                                                           String purpose) {
        String p = safe(purpose);
        String nameDot = residentName;

        String n = docName == null ? "" : docName.trim().toLowerCase();
        boolean goodMoralType = n.contains("good moral");

        List<String> out = new ArrayList<>();
        out.add("This is to certify that " + nameDot + ", of legal age, residing at " + address +
                ", is a bonafide resident of this barangay.");

        switch (n) {
            case "residency":
                out.add("Based on the records of this office, " + heShe + " has no derogatory record and is known to be of good moral character.");
                break;
            case "barangay clearance":
            case "barangay clearence":
                out.add("Based on the records of this office, " + heShe + " has no derogatory record and is known to be of good moral character.");
                break;
            case "indigency":
                out.add("Based on the records of this office, " + heShe + " is an indigent resident.");
                break;
            case "good moral character":
                out.add("Based on the records of this office, " + heShe + " is known to be of good moral character.");
                break;
            case "no income":
                out.add("Based on the records of this office, " + heShe + " has no regular source of income.");
                break;
            case "solo parent":
                out.add("Based on the records of this office, " + heShe + " is a solo parent.");
                break;
            case "barangay business clearance":
                out.add("Based on the records of this office, " + heShe + " is a bonafide resident of this barangay and may be issued with this clearance for the purpose of continuing lawful business.");
                break;
            case "death":
                out.add("This certification is issued upon request of the concerned party for the purpose of processing the necessary documentation.");
                break;
            case "transfer":
                out.add("This certification is issued to support the transfer of records upon request.");
                break;
            default:
                if (goodMoralType) {
                    out.add("Based on the records of this office, " + heShe + " is known to be of good moral character.");
                } else {
                    out.add("Based on the records of this office, " + heShe + " has no derogatory record and is known to be of good moral character.");
                }
                break;
        }

        if (!n.equals("death") && !n.equals("transfer")) {
            out.add("This certification is issued upon the request of the above-named person for " + (p.isEmpty() ? "the requested purpose" : p) + ".");
        } else {
            out.add("This certification is issued upon the request of the above-named person for " + (p.isEmpty() ? "the requested purpose" : p) + ".");
        }

        return out;
    }

    private static void addDraftWatermark(PdfWriter writer, Rectangle pageSize) {
        PdfContentByte cb = writer.getDirectContentUnder();
        try {
            BaseFont bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            float pageWidth = pageSize.getWidth();
            float pageHeight = pageSize.getHeight();
            cb.saveState();
            cb.setColorFill(new BaseColor(200, 200, 200));
            cb.beginText();
            cb.setFontAndSize(bf, 72);
            cb.showTextAligned(Element.ALIGN_CENTER, "ST. JUAN", pageWidth / 2, pageHeight / 2, 45);
            cb.endText();
            cb.restoreState();
        } catch (Exception e) {
            // Ignore watermark errors so PDF still generates.
        }
    }
}

