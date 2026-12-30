package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import motocare.model.DetailServis;
import motocare.model.Pelanggan;
import motocare.model.Pengguna;
import motocare.model.Servis;
import motocare.model.SukuCadang;
import motocare.report.ReportPrinter;

public class ServisPanel extends JPanel {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppServices services;
    private final Pengguna currentUser;

    private final DefaultTableModel servisModel;
    private final JTable servisTable;

    private final DefaultTableModel detailModel;
    private final JTable detailTable;

    private final JComboBox<ComboItem> cmbPelanggan = new JComboBox<>();
    private final JTextField txtKeluhan = new JTextField(22);
    private final JTextField txtBiayaJasa = new JTextField(12);

    private final JComboBox<ComboItem> cmbBarang = new JComboBox<>();
    private final JTextField txtQty = new JTextField(6);
    private final JTextField txtBayar = new JTextField(14);

    private final JLabel lblInfoServis = new JLabel("Pilih servis untuk mengelola detail & pembayaran.");
    private int selectedServisId = -1;
    private List<Servis> currentServisList = new ArrayList<>();

    public ServisPanel(AppServices services, Pengguna currentUser) {
        this.services = services;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top toolbar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnCetakStruk = new JButton("Cetak Struk");
        JButton btnSelesai = new JButton("Tandai Selesai");
        JButton btnHapusServis = new JButton("Hapus Servis");
        top.add(new JLabel("Transaksi Servis"));
        top.add(btnRefresh);
        top.add(btnCetakStruk);
        top.add(btnSelesai);
        top.add(btnHapusServis);
        add(top, BorderLayout.NORTH);

        // Split: Servis (top) & Detail + Pembayaran (bottom)
        servisModel = new DefaultTableModel(
            new String[]{"ID", "No. Servis", "Pelanggan", "No. Polisi", "Tanggal", "Jasa", "Total", "Status", "Bayar"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        servisTable = new JTable(servisModel);
        servisTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        servisTable.setRowHeight(24);

        JPanel detailSection = new JPanel(new BorderLayout(6, 6));
        detailSection.setBorder(BorderFactory.createTitledBorder("Detail Suku Cadang & Pembayaran"));
        detailSection.add(lblInfoServis, BorderLayout.NORTH);

        detailModel = new DefaultTableModel(
            new String[]{"ID Detail", "Suku Cadang", "Qty", "Harga Satuan", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        detailTable = new JTable(detailModel);
        detailTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        detailTable.setRowHeight(22);
        detailSection.add(new JScrollPane(detailTable), BorderLayout.CENTER);

        JPanel detailControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnTambahPart = new JButton("Tambah Part");
        JButton btnUbahQty = new JButton("Ubah Qty");
        JButton btnHapusPart = new JButton("Hapus Part");
        JButton btnBayar = new JButton("Proses Bayar");
        detailControls.add(new JLabel("Part:"));
        detailControls.add(cmbBarang);
        detailControls.add(new JLabel("Qty:"));
        detailControls.add(txtQty);
        detailControls.add(btnTambahPart);
        detailControls.add(btnUbahQty);
        detailControls.add(btnHapusPart);
        detailControls.add(new JLabel("Bayar:"));
        detailControls.add(txtBayar);
        detailControls.add(btnBayar);
        detailSection.add(detailControls, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT, new JScrollPane(servisTable), detailSection
        );
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        // Form pendaftaran / update servis
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Pendaftaran / Update Servis"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Pelanggan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cmbPelanggan, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Biaya Jasa"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4;
        form.add(txtBiayaJasa, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Keluhan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        form.add(txtKeluhan, gbc);

        JPanel formBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnDaftar = new JButton("Daftar Servis Baru");
        JButton btnUpdateInfo = new JButton("Update Keluhan & Jasa");
        formBtns.add(btnDaftar);
        formBtns.add(btnUpdateInfo);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        form.add(formBtns, gbc);
        add(form, BorderLayout.SOUTH);

        // Listeners
        btnRefresh.addActionListener(e -> refreshAll());
        btnDaftar.addActionListener(e -> daftarServis());
        btnUpdateInfo.addActionListener(e -> updateServisInfo());
        btnSelesai.addActionListener(e -> tandaiSelesai());
        btnHapusServis.addActionListener(e -> hapusServis());
        btnCetakStruk.addActionListener(e -> cetakStruk());

        btnTambahPart.addActionListener(e -> tambahPart());
        btnUbahQty.addActionListener(e -> ubahQtyPart());
        btnHapusPart.addActionListener(e -> hapusPart());
        btnBayar.addActionListener(e -> prosesBayar());

        servisTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onServisSelected();
            }
        });

        refreshAll();
    }

    public void refreshAll() {
        int prevSelectedId = selectedServisId;
        loadCombos();
        loadServisTable();

        if (prevSelectedId > 0) {
            for (int i = 0; i < servisModel.getRowCount(); i++) {
                if ((int) servisModel.getValueAt(i, 0) == prevSelectedId) {
                    servisTable.setRowSelectionInterval(i, i);
                    return;
                }
            }
        }
        selectedServisId = -1;
        detailModel.setRowCount(0);
        lblInfoServis.setText("Pilih servis untuk mengelola detail & pembayaran.");
    }

    private void loadCombos() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : services.getPelangganService().getAll()) {
                cmbPelanggan.addItem(new ComboItem(p.getId(), p.getNoPolisi() + " - " + p.getNama() + " (" + p.getTipeMotor() + ")"));
            }

            cmbBarang.removeAllItems();
            for (SukuCadang sc : services.getSukuCadangService().getAll()) {
                cmbBarang.addItem(new ComboItem(sc.getId(), sc.getKodeBarang() + " - " + sc.getNamaBarang() + " [Stok:" + sc.getStok() + "]"));
            }
        } catch (Exception ex) {
            showError("Gagal memuat dropdown: " + ex.getMessage());
        }
    }

    private void loadServisTable() {
        servisModel.setRowCount(0);
        try {
            currentServisList = services.getServisService().getAll();
            Map<Integer, Pelanggan> mapPelanggan = services.getPelangganMap();
            for (Servis s : currentServisList) {
                Pelanggan p = mapPelanggan.get(s.getPelangganId());
                servisModel.addRow(new Object[]{
                    s.getId(),
                    s.getNoServis(),
                    p == null ? "ID #" + s.getPelangganId() : p.getNama(),
                    p == null ? "-" : p.getNoPolisi(),
                    s.getTanggalMasuk() == null ? "-" : s.getTanggalMasuk().format(TGL),
                    ReportPrinter.formatRupiah(s.getBiayaJasa()),
                    ReportPrinter.formatRupiah(s.getTotalBiaya()),
                    s.getStatusServis(),
                    s.getStatusBayar()
                });
            }
        } catch (Exception ex) {
            showError("Gagal memuat daftar servis: " + ex.getMessage());
        }
    }

    private void onServisSelected() {
        int row = servisTable.getSelectedRow();
        if (row < 0) return;
        selectedServisId = (int) servisModel.getValueAt(row, 0);
        try {
            Servis s = services.getServisService().getById(selectedServisId);
            txtKeluhan.setText(s.getKeluhan());
            txtBiayaJasa.setText(s.getBiayaJasa() == null ? "0.00" : s.getBiayaJasa().toPlainString());
            selectComboById(cmbPelanggan, s.getPelangganId());

            lblInfoServis.setText(String.format(
                "%s | Status: %s | Bayar: %s | Total: %s",
                s.getNoServis(), s.getStatusServis(), s.getStatusBayar(),
                ReportPrinter.formatRupiah(s.getTotalBiaya())
            ));

            detailModel.setRowCount(0);
            Map<Integer, SukuCadang> mapBarang = services.getSukuCadangMap();
            List<DetailServis> details = services.getServisService().getDetailByServisId(selectedServisId);
            for (DetailServis d : details) {
                SukuCadang sc = mapBarang.get(d.getSukuCadangId());
                detailModel.addRow(new Object[]{
                    d.getId(),
                    sc == null ? "ID #" + d.getSukuCadangId() : sc.getNamaBarang(),
                    d.getJumlah(),
                    ReportPrinter.formatRupiah(d.getHargaSatuan()),
                    ReportPrinter.formatRupiah(d.getSubtotal())
                });
            }
        } catch (Exception ex) {
            showError("Gagal memuat detail servis: " + ex.getMessage());
        }
    }

    private void daftarServis() {
        ComboItem pelanggan = (ComboItem) cmbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            showError("Pilih pelanggan terlebih dahulu.");
            return;
        }
        try {
            BigDecimal biayaJasa = new BigDecimal(txtBiayaJasa.getText().trim());
            Servis created = services.getServisService().daftarServis(
                "", pelanggan.id, currentUser.getId(), txtKeluhan.getText(), biayaJasa
            );
            selectedServisId = created.getId();
            JOptionPane.showMessageDialog(this, "Servis terdaftar: " + created.getNoServis());
            txtKeluhan.setText("");
            txtBiayaJasa.setText("");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateServisInfo() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu.");
            return;
        }
        try {
            BigDecimal biayaJasa = new BigDecimal(txtBiayaJasa.getText().trim());
            services.getServisService().updateServis(selectedServisId, txtKeluhan.getText(), biayaJasa);
            JOptionPane.showMessageDialog(this, "Keluhan & biaya jasa diperbarui.");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void tambahPart() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu.");
            return;
        }
        ComboItem part = (ComboItem) cmbBarang.getSelectedItem();
        if (part == null) {
            showError("Pilih suku cadang terlebih dahulu.");
            return;
        }
        try {
            int qty = Integer.parseInt(txtQty.getText().trim());
            services.getServisService().tambahSukuCadang(selectedServisId, part.id, qty);
            txtQty.setText("");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void ubahQtyPart() {
        int row = detailTable.getSelectedRow();
        if (row < 0) {
            showError("Pilih baris suku cadang di tabel detail.");
            return;
        }
        int detailId = (int) detailModel.getValueAt(row, 0);
        String input = JOptionPane.showInputDialog(this, "Masukkan jumlah baru:", detailModel.getValueAt(row, 2));
        if (input == null) return;
        try {
            int qtyBaru = Integer.parseInt(input.trim());
            services.getServisService().ubahJumlahSukuCadang(detailId, qtyBaru);
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusPart() {
        int row = detailTable.getSelectedRow();
        if (row < 0) {
            showError("Pilih baris suku cadang di tabel detail.");
            return;
        }
        int detailId = (int) detailModel.getValueAt(row, 0);
        try {
            services.getServisService().hapusDetailSukuCadang(detailId);
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void tandaiSelesai() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu.");
            return;
        }
        try {
            services.getServisService().tandaiSelesaiDikerjakan(selectedServisId);
            JOptionPane.showMessageDialog(this, "Status servis diubah menjadi SELESAI_DIKERJAKAN.");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void prosesBayar() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu.");
            return;
        }
        try {
            BigDecimal bayar = new BigDecimal(txtBayar.getText().trim());
            Servis paid = services.getServisService().prosesPembayaran(selectedServisId, bayar);
            txtBayar.setText("");
            JOptionPane.showMessageDialog(
                this,
                "Pembayaran LUNAS!\nKembalian: " + ReportPrinter.formatRupiah(paid.getKembalian())
            );
            refreshAll();
            cetakStruk();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusServis() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this, "Hapus data servis terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            services.getServisService().hapusServis(selectedServisId);
            selectedServisId = -1;
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void cetakStruk() {
        if (selectedServisId <= 0) {
            showError("Pilih servis terlebih dahulu untuk mencetak struk.");
            return;
        }
        try {
            Servis s = services.getServisService().getById(selectedServisId);
            Pelanggan p = services.getPelangganService().getById(s.getPelangganId());
            Pengguna petugas = services.getAuthService().findById(s.getPenggunaId()).orElse(currentUser);
            List<DetailServis> details = services.getServisService().getDetailByServisId(selectedServisId);
            Map<Integer, SukuCadang> mapBarang = services.getSukuCadangMap();

            String struk = ReportPrinter.cetakStrukServis(s, p, petugas, details, mapBarang);
            new PreviewLaporanDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Struk Servis - " + s.getNoServis(),
                struk,
                "struk-" + s.getNoServis().toLowerCase() + ".txt"
            ).setVisible(true);
        } catch (Exception ex) {
            showError("Gagal mencetak struk: " + ex.getMessage());
        }
    }

    private void selectComboById(JComboBox<ComboItem> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static final class ComboItem {
        final int id;
        final String label;

        ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
