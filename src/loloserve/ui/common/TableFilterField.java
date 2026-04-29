package loloserve.ui.common;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import loloserve.pdf.PdfExportUtil;

/**
 * Text field that filters a {@link javax.swing.JTable} (visible rows only for PDF export).
 * Path: LoloServe/src/loloserve/ui/common/TableFilterField.java
 */
public class TableFilterField extends JTextField {

    public TableFilterField(javax.swing.JTable table) {
        getDocument().addDocumentListener(new DocumentListener() {
            private void go() {
                PdfExportUtil.applyGlobalFilter(table, getText());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                go();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                go();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                go();
            }
        });
    }

    public static void installSorter(javax.swing.JTable table, TableModel model) {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
    }
}
