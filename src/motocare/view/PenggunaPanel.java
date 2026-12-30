package motocare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import motocare.model.Pengguna;

public class PenggunaPanel extends JPanel {
    private final AppServices services;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"KASIR", "ADMIN"});

    private int selectedId = -1;

    public PenggunaPanel(AppServices services) {
        this.services = services;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnRefresh = new JButton("Refresh");
        top.add(new JLabel("Manajemen Pengguna (Admin)"));
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Username", "Nama Lengkap", "Role"}, 0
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
        form.setBorder(BorderFactory.createTitledBorder("Tambah / Edit Pengguna"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Username", txtUsername);
        addField(form, gbc, 1, "Password (untuk akun baru)", txtPassword);
        addField(form, gbc, 2, "Nama Lengkap", txtNama);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(new JLabel("Role"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cmbRole, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = new JButton("Daftarkan Akun");
        JButton btnUpdate = new JButton("Update Profil");
        JButton btnReset = new JButton("Reset");
        buttons.add(btnTambah);
        buttons.add(btnUpdate);
        buttons.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        form.add(buttons, gbc);
        add(form, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData());
        btnTambah.addActionListener(e -> registerUser());
        btnUpdate.addActionListener(e -> updateProfil());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtUsername.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtNama.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                cmbRole.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
                txtPassword.setText("");
            }
        });

        loadData();
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Pengguna> users = services.getAuthService().getAllPengguna();
            for (Pengguna u : users) {
                tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getNamaLengkap(), u.getRole()});
            }
        } catch (Exception ex) {
            showError("Gagal memuat pengguna: " + ex.getMessage());
        }
    }

    private void registerUser() {
        try {
            String pass = new String(txtPassword.getPassword());
            String role = (String) cmbRole.getSelectedItem();
            services.getAuthService().register(txtUsername.getText(), pass, txtNama.getText(), role);
            JOptionPane.showMessageDialog(this, "Akun pengguna berhasil didaftarkan.");
            resetForm();
            loadData();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateProfil() {
        if (selectedId <= 0) {
            showError("Pilih pengguna di tabel terlebih dahulu.");
            return;
        }
        try {
            String role = (String) cmbRole.getSelectedItem();
            services.getAuthService().updateProfil(selectedId, txtUsername.getText(), txtNama.getText(), role);
            JOptionPane.showMessageDialog(this, "Profil pengguna diperbarui.");
            resetForm();
            loadData();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtUsername.setText("");
        txtPassword.setText("");
        txtNama.setText("");
        cmbRole.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
