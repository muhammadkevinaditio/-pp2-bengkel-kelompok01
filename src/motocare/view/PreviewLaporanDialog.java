package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import motocare.report.ReportPrinter;

public class PreviewLaporanDialog extends JDialog {
    private final JTextArea textArea;
    private final String defaultFileName;

    public PreviewLaporanDialog(Window owner, String title, String content, String defaultFileName) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.defaultFileName = (defaultFileName == null || defaultFileName.isBlank())
            ? "laporan-motocare.txt"
            : defaultFileName.trim();

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        textArea = new JTextArea(content == null ? "" : content);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setMargin(new java.awt.Insets(10, 12, 10, 12));
        textArea.setCaretPosition(0);

        root.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnSimpan = new JButton("Simpan ke .txt");
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");

        btnSimpan.addActionListener(e -> simpanKeFile());
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());

        actions.add(btnSimpan);
        actions.add(btnCetak);
        actions.add(btnTutup);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(780, 560);
        setLocationRelativeTo(owner);
    }

    private void simpanKeFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan sebagai File Teks");
        chooser.setFileFilter(new FileNameExtensionFilter("File Teks (*.txt)", "txt"));

        String suggested = defaultFileName.toLowerCase().endsWith(".txt")
            ? defaultFileName
            : defaultFileName + ".txt";
        chooser.setSelectedFile(new File(suggested));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase().endsWith(".txt")) {
            selected = new File(selected.getParentFile(), selected.getName() + ".txt");
        }

        if (selected.exists()) {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "File sudah ada. Timpa file tersebut?\n" + selected.getAbsolutePath(),
                "Konfirmasi Timpa File",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            Path saved = ReportPrinter.simpanKeFile(textArea.getText(), selected.toPath());
            JOptionPane.showMessageDialog(
                this,
                "Berhasil disimpan ke:\n" + saved.toAbsolutePath(),
                "Simpan Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan file: " + ex.getMessage(),
                "Error Simpan File",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cetak() {
        try {
            boolean done = textArea.print();
            if (done) {
                JOptionPane.showMessageDialog(
                    this,
                    "Dokumen berhasil dikirim ke printer.",
                    "Cetak Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mencetak: " + ex.getMessage(),
                "Error Cetak",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

