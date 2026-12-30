package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import motocare.model.SukuCadang;
import motocare.report.ReportPrinter;

public class SukuCadangPanel extends JPanel {
    private final AppServices services;
    private final boolean isAdmin;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtCari = new JTextField(18);
    private final JTextField txtKode = new JTextField(16);
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtHarga = new JTextField(16);
    private final JTextField txtStok = new JTextField(10);
    private final JTextField txtStokMin = new JTextField(10);

    private int selectedId = -1;

    public SukuCadangPanel(AppServices services, boolean isAdmin) {
        this.services = services;
        this.isAdmin = isAdmin;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnCari = new JButton("Cari");
        JButton btnMenipis = new JButton("Filter Stok Menipis");
        JButton btnRefresh = new JButton("Semua");
        top.add(new JLabel("Cari Nama:"));
        top.add(txtCari);
        top.add(btnCari);
        top.add(btnMenipis);
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Barang", "Harga Jual", "Stok", "Stok Min", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder(
            isAdmin ? "Form Data Suku Cadang (Admin)" : "Detail Suku Cadang (Hanya Lihat - Kasir)"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Kode Barang", txtKode);
        addField(form, gbc, 1, "Nama Barang", txtNama);
        addField(form, gbc, 2, "Harga Jual", txtHarga);
        addField(form, gbc, 3, "Stok", txtStok);
        addField(form, gbc, 4, "Stok Minimum", txtStokMin);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        btnTambah.setEnabled(isAdmin);
        btnUpdate.setEnabled(isAdmin);
        btnHapus.setEnabled(isAdmin);
        txtKode.setEditable(isAdmin);
        txtNama.setEditable(isAdmin);
        txtHarga.setEditable(isAdmin);
        txtStok.setEditable(isAdmin);
        txtStokMin.setEditable(isAdmin);

        buttons.add(btnTambah);
        buttons.add(btnUpdate);
        buttons.add(btnHapus);
        buttons.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);
        add(form, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData("", false));
        btnMenipis.addActionListener(e -> loadData("", true));
        btnCari.addActionListener(e -> loadData(txtCari.getText().trim(), false));
        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                try {
                    SukuCadang sc = services.getSukuCadangService().getById(selectedId);
                    txtKode.setText(sc.getKodeBarang());
                    txtNama.setText(sc.getNamaBarang());
                    txtHarga.setText(sc.getHargaJual().toPlainString());
                    txtStok.setText(String.valueOf(sc.getStok()));
                    txtStokMin.setText(String.valueOf(sc.getStokMinimum()));
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        loadData("", false);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    public void loadData(String keyword, boolean onlyMenipis) {
        tableModel.setRowCount(0);
        try {
            List<SukuCadang> list;
            if (onlyMenipis) {
                list = services.getSukuCadangService().getStokMenipis();
            } else if (keyword == null || keyword.isBlank()) {
                list = services.getSukuCadangService().getAll();
            } else {
                list = services.getSukuCadangService().searchByNama(keyword);
            }
            for (SukuCadang sc : list) {
                String status = sc.getStok() == 0 ? "HABIS"
                    : (sc.getStok() <= sc.getStokMinimum() ? "MENIPIS" : "AMAN");
                tableModel.addRow(new Object[]{
                    sc.getId(), sc.getKodeBarang(), sc.getNamaBarang(),
                    ReportPrinter.formatRupiah(sc.getHargaJual()),
                    sc.getStok(), sc.getStokMinimum(), status
                });
            }
        } catch (Exception ex) {
            showError("Gagal memuat suku cadang: " + ex.getMessage());
        }
    }

    private void tambah() {
        if (!isAdmin) return;
        try {
            BigDecimal harga = new BigDecimal(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            int stokMin = Integer.parseInt(txtStokMin.getText().trim());
            services.getSukuCadangService().tambah(
                txtKode.getText(), txtNama.getText(), harga, stok, stokMin
            );
            JOptionPane.showMessageDialog(this, "Suku cadang berhasil ditambahkan.");
            resetForm();
            loadData("", false);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void update() {
        if (!isAdmin) return;
        if (selectedId <= 0) {
            showError("Pilih suku cadang di tabel terlebih dahulu.");
            return;
        }
        try {
            BigDecimal harga = new BigDecimal(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            int stokMin = Integer.parseInt(txtStokMin.getText().trim());
            services.getSukuCadangService().update(
                selectedId, txtKode.getText(), txtNama.getText(), harga, stok, stokMin
            );
            JOptionPane.showMessageDialog(this, "Suku cadang berhasil diperbarui.");
            resetForm();
            loadData("", false);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapus() {
        if (!isAdmin) return;
        if (selectedId <= 0) {
            showError("Pilih suku cadang di tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this, "Hapus suku cadang terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            services.getSukuCadangService().hapus(selectedId);
            JOptionPane.showMessageDialog(this, "Suku cadang berhasil dihapus.");
            resetForm();
            loadData("", false);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtStokMin.setText("");
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
