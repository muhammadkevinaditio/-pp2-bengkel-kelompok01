package motocare.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import motocare.model.Pengguna;

public class LoginFrame extends JFrame {
    private static final Color HEADER_BG = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(249, 115, 22);
    private static final Color ERROR_RED = new Color(185, 28, 28);
    private static final Color FOOTER_BG = new Color(248, 250, 252);

    private final AppServices services;
    private final Consumer<Pengguna> onLoginSuccess;

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JCheckBox chkShowPassword = new JCheckBox("Tampilkan password");
    private final JLabel lblError = new JLabel(" ", SwingConstants.LEFT);
    private final JButton btnLogin = new JButton("Masuk");
    private final char defaultEchoChar;

    public LoginFrame(AppServices services, Consumer<Pengguna> onLoginSuccess) {
        this.services = services;
        this.onLoginSuccess = onLoginSuccess;
        this.defaultEchoChar = txtPassword.getEchoChar();

        initUI();
    }

    private void initUI() {
        setTitle("Login - MotoCare");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 4, 0, ACCENT),
            BorderFactory.createEmptyBorder(22, 28, 20, 28)
        ));

        JLabel lblTitle = new JLabel("MotoCare");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Manajemen Bengkel Motor");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(new Color(203, 213, 225));
        lblSub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        header.add(lblTitle);
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(22, 28, 16, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        form.add(lblUser, gbc);

        gbc.gridy = 1;
        txtUsername.setPreferredSize(new Dimension(280, 34));
        form.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(10, 0, 4, 0);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));
        form.add(lblPass, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 4, 0);
        txtPassword.setPreferredSize(new Dimension(280, 34));
        form.add(txtPassword, gbc);

        gbc.gridy = 4;
        chkShowPassword.setBackground(Color.WHITE);
        chkShowPassword.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chkShowPassword.addActionListener(e -> {
            txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEchoChar);
        });
        form.add(chkShowPassword, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(6, 0, 6, 0);
        lblError.setForeground(ERROR_RED);
        lblError.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblError.setPreferredSize(new Dimension(280, 18));
        form.add(lblError, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 0, 0);
        btnLogin.setPreferredSize(new Dimension(280, 38));
        btnLogin.setBackground(HEADER_BG);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLogin.setOpaque(true);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> doLogin());
        form.add(btnLogin, gbc);

        root.add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(FOOTER_BG);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 28, 10, 28)
        ));
        JLabel lblHint = new JLabel("Demo: admin / admin123  |  kasir / kasir123", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblHint.setForeground(new Color(100, 116, 139));
        footer.add(lblHint, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty()) {
            lblError.setText("Username tidak boleh kosong.");
            txtUsername.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            lblError.setText("Password tidak boleh kosong.");
            txtPassword.requestFocusInWindow();
            return;
        }

        lblError.setText(" ");
        try {
            Pengguna user = services.getAuthService().login(username, password);
            dispose();
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } catch (IllegalArgumentException ex) {
            lblError.setText(ex.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (Exception ex) {
            lblError.setText("Gagal login: " + ex.getMessage());
        }
    }
}

