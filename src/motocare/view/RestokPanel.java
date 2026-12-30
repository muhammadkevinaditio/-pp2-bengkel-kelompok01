package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import motocare.model.Pengguna;
import motocare.model.Restok;
import motocare.model.SukuCadang;
import motocare.report.ReportPrinter;

public class RestokPanel extends JPanel {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppServices services;
    private final Pengguna currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<ComboItem> cmbBarang = new JComboBox<>();
    private final JTextField txtSupplier = new JTextField(18);
    private final JTextField txtJumlah = new JTextField(10);
    private final JTextField txtHargaBeli = new JTextField(14);

    public RestokPanel(AppServices services, Pengguna currentUser) {
        this.services = services;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnRefresh = new JButton("Refresh");
        top.add(new JLabel("Riwayat Restok Suku Cadang"));
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "No. Restok", "Tanggal", "Suku Cadang", "Supplier", "Masuk", "Harga Beli", "Total Beli", "Petugas"}, 0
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
        form.setBorder(BorderFactory.createTitledBorder("Catat Restok Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Suku Cadang"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cmbBarang, gbc);

        addField(form, gbc, 1, "Supplier", txtSupplier);
        addField(form, gbc, 2, "Jumlah Masuk", txtJumlah);
        addField(form, gbc, 3, "Harga Beli Satuan", txtHargaBeli);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnSimpan = new JButton("Catat Restok");
        JButton btnHapus = new JButton("Hapus Riwayat");
        buttons.add(btnSimpan);
        buttons.add(btnHapus);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        form.add(buttons, gbc);
        add(form, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshAll());
        btnSimpan.addActionListener(e -> catatRestok());
        btnHapus.addActionListener(e -> hapusRestok());

        refreshAll();
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    public void refreshAll() {
        cmbBarang.removeAllItems();
        try {
            for (SukuCadang sc : services.getSukuCadangService().getAll()) {
                cmbBarang.addItem(new ComboItem(sc.getId(), sc.getKodeBarang() + " - " + sc.getNamaBarang() + " (Stok: " + sc.getStok() + ")"));
            }

            tableModel.setRowCount(0);
            Map<Integer, SukuCadang> mapBarang = services.getSukuCadangMap();
            Map<Integer, Pengguna> mapUser = services.getPenggunaMap();
            List<Restok> list = services.getRestokService().getAll();
            for (Restok r : list) {
                SukuCadang sc = mapBarang.get(r.getSukuCadangId());
                Pengguna u = mapUser.get(r.getPenggunaId());
                tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getNoRestok(),
                    r.getTanggalRestok() == null ? "-" : r.getTanggalRestok().format(TGL),
                    sc == null ? "ID #" + r.getSukuCadangId() : sc.getNamaBarang(),
                    r.getSupplier(),
                    r.getJumlahMasuk(),
                    ReportPrinter.formatRupiah(r.getHargaBeliSatuan()),
                    ReportPrinter.formatRupiah(r.getTotalBeli()),
                    u == null ? "ID #" + r.getPenggunaId() : u.getNamaLengkap()
                });
            }
        } catch (Exception ex) {
            showError("Gagal memuat restok: " + ex.getMessage());
        }
    }

    private void catatRestok() {
        ComboItem selected = (ComboItem) cmbBarang.getSelectedItem();
        if (selected == null) {
            showError("Pilih suku cadang terlebih dahulu.");
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            BigDecimal hargaBeli = new BigDecimal(txtHargaBeli.getText().trim());
            services.getRestokService().catatRestok(
                "", selected.id, currentUser.getId(), txtSupplier.getText(), jumlah, hargaBeli
            );
            JOptionPane.showMessageDialog(this, "Restok berhasil dicatat & stok bertambah.");
            txtSupplier.setText("");
            txtJumlah.setText("");
            txtHargaBeli.setText("");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusRestok() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Pilih baris restok yang ingin dihapus.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(
            this, "Hapus riwayat restok terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            services.getRestokService().hapusRestok(id);
            JOptionPane.showMessageDialog(this, "Riwayat restok berhasil dihapus.");
            refreshAll();
        } catch (Exception ex) {
            showError(ex.getMessage());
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
