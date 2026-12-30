package motocare.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import motocare.model.Pengguna;

public class MainFrame extends JFrame {
    private static final Color HEADER_BG = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(249, 115, 22);
    private static final Color STATUS_BG = new Color(248, 250, 252);

    private final AppServices services;
    private final Pengguna currentUser;
    private final Runnable onLogout;
    private final boolean isAdmin;

    private final JTabbedPane tabs = new JTabbedPane();
    private final ServisPanel servisPanel;
    private final PelangganPanel pelangganPanel;
    private final SukuCadangPanel sukuCadangPanel;
    private RestokPanel restokPanel;
    private LaporanPanel laporanPanel;
    private PenggunaPanel penggunaPanel;

    public MainFrame(AppServices services, Pengguna currentUser, Runnable onLogout) {
        this.services = services;
        this.currentUser = currentUser;
        this.onLogout = onLogout;
        this.isAdmin = services.getAuthService().isAdmin();

        this.servisPanel = new ServisPanel(services, currentUser);
        this.pelangganPanel = new PelangganPanel(services);
        this.sukuCadangPanel = new SukuCadangPanel(services, isAdmin);
        if (isAdmin) {
            this.restokPanel = new RestokPanel(services, currentUser);
            this.laporanPanel = new LaporanPanel(services);
            this.penggunaPanel = new PenggunaPanel(services);
        }

        initUI();
    }

    private void initUI() {
        setTitle("MotoCare - Sistem Manajemen Bengkel Motor (" + currentUser.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));
        setSize(1180, 740);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);

        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Transaksi Servis", servisPanel);
        tabs.addTab("Pelanggan", pelangganPanel);
        tabs.addTab(isAdmin ? "Suku Cadang" : "Suku Cadang (Lihat)", sukuCadangPanel);

        if (isAdmin) {
            tabs.addTab("Restok", restokPanel);
            tabs.addTab("Laporan", laporanPanel);
            tabs.addTab("Pengguna", penggunaPanel);
        }

        tabs.addChangeListener(e -> refreshSelectedTab());
        root.add(tabs, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 4, 0, ACCENT),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("MotoCare");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Manajemen Bengkel Motor");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        brand.add(lblTitle);
        brand.add(lblSub);
        header.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        JLabel lblUser = new JLabel(
            currentUser.getNamaLengkap() + "  [" + currentUser.getRole() + "]"
        );
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(Color.WHITE);

        JButton btnUbahPass = createHeaderButton("Ubah Password", new Color(51, 65, 85));
        JButton btnLogout = createHeaderButton("Logout", new Color(185, 28, 28));

        btnUbahPass.addActionListener(e -> bukaDialogUbahPassword());
        btnLogout.addActionListener(e -> logout());

        right.add(lblUser);
        right.add(btnUbahPass);
        right.add(btnLogout);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JButton createHeaderButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(STATUS_BG);
        status.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));

        String akses = isAdmin
            ? "Hak Akses: ADMIN (Penuh - Master, Transaksi, Restok, Laporan, Pengguna)"
            : "Hak Akses: KASIR (Operasional - Transaksi Servis, Pelanggan, Lihat Stok)";
        JLabel lblLeft = new JLabel(akses, SwingConstants.LEFT);
        lblLeft.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblLeft.setForeground(new Color(71, 85, 105));

        JLabel lblRight = new JLabel("Login sebagai: " + currentUser.getUsername(), SwingConstants.RIGHT);
        lblRight.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblRight.setForeground(new Color(100, 116, 139));

        status.add(lblLeft, BorderLayout.WEST);
        status.add(lblRight, BorderLayout.EAST);
        return status;
    }

    private void refreshSelectedTab() {
        Component selected = tabs.getSelectedComponent();
        if (selected == servisPanel) {
            servisPanel.refreshAll();
        } else if (selected == pelangganPanel) {
            pelangganPanel.loadData("");
        } else if (selected == sukuCadangPanel) {
            sukuCadangPanel.loadData("", false);
        } else if (selected == restokPanel && restokPanel != null) {
            restokPanel.refreshAll();
        } else if (selected == laporanPanel && laporanPanel != null) {
            laporanPanel.tampilLaporanTransaksi();
        } else if (selected == penggunaPanel && penggunaPanel != null) {
            penggunaPanel.loadData();
        }
    }

    private void bukaDialogUbahPassword() {
        JPasswordField txtLama = new JPasswordField(18);
        JPasswordField txtBaru = new JPasswordField(18);
        JPasswordField txtKonfirmasi = new JPasswordField(18);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Password Lama"), gbc);
        gbc.gridx = 1;
        panel.add(txtLama, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password Baru"), gbc);
        gbc.gridx = 1;
        panel.add(txtBaru, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Konfirmasi Baru"), gbc);
        gbc.gridx = 1;
        panel.add(txtKonfirmasi, gbc);

        int result = JOptionPane.showConfirmDialog(
            this, panel, "Ubah Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String lama = new String(txtLama.getPassword());
        String baru = new String(txtBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        if (baru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password baru tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!baru.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak cocok.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            services.getAuthService().ubahPassword(currentUser.getId(), lama, baru);
            JOptionPane.showMessageDialog(this, "Password berhasil diubah.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah Password", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this, "Keluar dari sesi " + currentUser.getUsername() + "?", "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        services.getAuthService().logout();
        dispose();
        if (onLogout != null) {
            onLogout.run();
        }
    }
}
