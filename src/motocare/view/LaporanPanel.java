package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import motocare.model.Pelanggan;
import motocare.model.Pengguna;
import motocare.model.Restok;
import motocare.model.Servis;
import motocare.model.SukuCadang;
import motocare.report.ReportPrinter;

public class LaporanPanel extends JPanel {
    private final AppServices services;
    private final JComboBox<String> cmbFilterBayar = new JComboBox<>(
        new String[]{"Semua Transaksi", "LUNAS", "BELUM_LUNAS"}
    );
    private final JTextArea txtPreview = new JTextArea();
    private String lastFileName = "laporan-motocare.txt";

    public LaporanPanel(AppServices services) {
        this.services = services;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnTransaksi = new JButton("Laporan Transaksi");
        JButton btnStokMenipis = new JButton("Laporan Stok Menipis");
        JButton btnRestok = new JButton("Laporan Restok");
        JButton btnDialog = new JButton("Buka Dialog Simpan / Cetak");

        toolbar.add(new JLabel("Filter:"));
        toolbar.add(cmbFilterBayar);
        toolbar.add(btnTransaksi);
        toolbar.add(btnStokMenipis);
        toolbar.add(btnRestok);
        toolbar.add(btnDialog);
        add(toolbar, BorderLayout.NORTH);

        txtPreview.setEditable(false);
        txtPreview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtPreview.setMargin(new Insets(10, 12, 10, 12));
        add(new JScrollPane(txtPreview), BorderLayout.CENTER);

        btnTransaksi.addActionListener(e -> tampilLaporanTransaksi());
        btnStokMenipis.addActionListener(e -> tampilLaporanStokMenipis());
        btnRestok.addActionListener(e -> tampilLaporanRestok());
        btnDialog.addActionListener(e -> bukaDialog());

        tampilLaporanTransaksi();
    }

    public void tampilLaporanTransaksi() {
        try {
            String filter = (String) cmbFilterBayar.getSelectedItem();
            List<Servis> data = "Semua Transaksi".equals(filter)
                ? services.getServisService().getAll()
                : services.getServisService().getByStatusBayar(filter);
            Map<Integer, Pelanggan> mapPelanggan = services.getPelangganMap();
            String report = ReportPrinter.cetakLaporanTransaksi(data, mapPelanggan, filter);
            txtPreview.setText(report);
            txtPreview.setCaretPosition(0);
            lastFileName = "laporan-transaksi.txt";
        } catch (Exception ex) {
            showError("Gagal membuat laporan transaksi: " + ex.getMessage());
        }
    }

    public void tampilLaporanStokMenipis() {
        try {
            List<SukuCadang> data = services.getSukuCadangService().getStokMenipis();
            String report = ReportPrinter.cetakLaporanStokMenipis(data);
            txtPreview.setText(report);
            txtPreview.setCaretPosition(0);
            lastFileName = "laporan-stok-menipis.txt";
        } catch (Exception ex) {
            showError("Gagal membuat laporan stok menipis: " + ex.getMessage());
        }
    }

    public void tampilLaporanRestok() {
        try {
            List<Restok> data = services.getRestokService().getAll();
            Map<Integer, SukuCadang> mapBarang = services.getSukuCadangMap();
            Map<Integer, Pengguna> mapUser = services.getPenggunaMap();
            String report = ReportPrinter.cetakLaporanRestok(data, mapBarang, mapUser);
            txtPreview.setText(report);
            txtPreview.setCaretPosition(0);
            lastFileName = "laporan-restok.txt";
        } catch (Exception ex) {
            showError("Gagal membuat laporan restok: " + ex.getMessage());
        }
    }

    private void bukaDialog() {
        if (txtPreview.getText().isBlank()) {
            showError("Belum ada konten laporan untuk disimpan.");
            return;
        }
        new PreviewLaporanDialog(
            javax.swing.SwingUtilities.getWindowAncestor(this),
            "Preview & Ekspor Laporan",
            txtPreview.getText(),
            lastFileName
        ).setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
