package tokosembako.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import tokosembako.controller.AuthController;

/** Halaman login admin (use case Login; FR-11, FR-12). */
public class FormLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private final AuthController auth;
    private final Runnable setelahLogin;
    private final JTextField fieldUsername = new JTextField(18);
    private final JPasswordField fieldPassword = new JPasswordField(18);
    private final JLabel labelStatus = new JLabel(" ", SwingConstants.CENTER);

    public FormLogin(AuthController auth, Runnable setelahLogin) {
        super("Login Admin - Tokosembako");
        this.auth = auth;
        this.setelahLogin = setelahLogin;
        susunTampilan();
    }

    private void susunTampilan() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x1F3864));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel judul = new JLabel("Toko Sembako Berkah Jaya");
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        JLabel sub = new JLabel("Sistem Data Mining Persediaan Stok (K-Means)");
        sub.setForeground(new Color(0xD9E2F3));
        header.add(judul, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Username"), c);
        c.gridx = 1;
        form.add(fieldUsername, c);
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Password"), c);
        c.gridx = 1;
        form.add(fieldPassword, c);
        JButton tombol = new JButton("Login");
        tombol.setPreferredSize(new Dimension(120, 32));
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(14, 4, 4, 4);
        form.add(tombol, c);
        labelStatus.setForeground(new Color(0xC00000));
        c.gridy = 3; c.insets = new Insets(4, 4, 4, 4);
        form.add(labelStatus, c);

        tombol.addActionListener(e -> prosesLogin());
        fieldPassword.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(tombol);

        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(form, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void prosesLogin() {
        try {
            if (auth.validasiLogin(fieldUsername.getText(), new String(fieldPassword.getPassword()))) {
                labelStatus.setText(" ");
                fieldPassword.setText("");
                setelahLogin.run();
                dispose();
            } else {
                labelStatus.setText("Username atau password salah. Akses ditolak.");
                fieldPassword.setText("");
            }
        } catch (SQLException ex) {
            labelStatus.setText("Gagal terhubung ke basis data: " + ex.getMessage());
        }
    }

    public JTextField getFieldUsername() { return fieldUsername; }
    public JPasswordField getFieldPassword() { return fieldPassword; }
    public JLabel getLabelStatus() { return labelStatus; }
}
