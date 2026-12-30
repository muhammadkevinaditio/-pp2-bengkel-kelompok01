package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import motocare.model.Pelanggan;

public class PelangganPanel extends JPanel {
    private final AppServices services;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtCari = new JTextField(18);
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtTelepon = new JTextField(18);
    private final JTextField txtNoPolisi = new JTextField(18);
    private final JTextField txtTipeMotor = new JTextField(18);

    private int selectedId = -1;

    public PelangganPanel(AppServices services) {
        this.services = services;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top search bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");
        top.add(new JLabel("Cari (Nama / No. Polisi):"));
        top.add(txtCari);
        top.add(btnCari);
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Nama", "No. Telepon", "No. Polisi", "Tipe Motor"}, 0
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

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Data Pelanggan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Nama", txtNama);
        addField(form, gbc, 1, "No. Telepon", txtTelepon);
        addField(form, gbc, 2, "No. Polisi", txtNoPolisi);
        addField(form, gbc, 3, "Tipe Motor", txtTipeMotor);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        buttons.add(btnTambah);
        buttons.add(btnUpdate);
        buttons.add(btnHapus);
        buttons.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);
        add(form, BorderLayout.SOUTH);

        // Events
        btnRefresh.addActionListener(e -> loadData(""));
        btnCari.addActionListener(e -> loadData(txtCari.getText().trim()));
        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtTelepon.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                txtNoPolisi.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtTipeMotor.setText(String.valueOf(tableModel.getValueAt(row, 4)));
            }
        });

        loadData("");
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

    public void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Pelanggan> list = (keyword == null || keyword.isBlank())
                ? services.getPelangganService().getAll()
                : services.getPelangganService().search(keyword);
            for (Pelanggan p : list) {
                tableModel.addRow(new Object[]{
                    p.getId(), p.getNama(), p.getNoTelepon(), p.getNoPolisi(), p.getTipeMotor()
                });
            }
        } catch (Exception ex) {
            showError("Gagal memuat pelanggan: " + ex.getMessage());
        }
    }

    private void tambah() {
        try {
            services.getPelangganService().tambah(
                txtNama.getText(), txtTelepon.getText(), txtNoPolisi.getText(), txtTipeMotor.getText()
            );
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil ditambahkan.");
            resetForm();
            loadData("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void update() {
        if (selectedId <= 0) {
            showError("Pilih data pelanggan di tabel terlebih dahulu.");
            return;
        }
        try {
            services.getPelangganService().update(
                selectedId, txtNama.getText(), txtTelepon.getText(), txtNoPolisi.getText(), txtTipeMotor.getText()
            );
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil diperbarui.");
            resetForm();
            loadData("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapus() {
        if (selectedId <= 0) {
            showError("Pilih data pelanggan di tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this, "Hapus pelanggan terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            services.getPelangganService().hapus(selectedId);
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus.");
            resetForm();
            loadData("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtTelepon.setText("");
        txtNoPolisi.setText("");
        txtTipeMotor.setText("");
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
