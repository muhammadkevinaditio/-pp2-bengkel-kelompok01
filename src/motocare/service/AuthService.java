package motocare.service;

import java.util.List;
import java.util.Optional;
import motocare.dao.PenggunaDao;
import motocare.model.Admin;
import motocare.model.Kasir;
import motocare.model.Pengguna;
import motocare.util.PasswordUtil;
import motocare.util.ValidationUtil;

public class AuthService {
    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_KASIR = "KASIR";

    private final PenggunaDao penggunaDao;
    private Pengguna currentUser;

    public AuthService(PenggunaDao penggunaDao) {
        if (penggunaDao == null) {
            throw new IllegalArgumentException("PenggunaDao tidak boleh null.");
        }
        this.penggunaDao = penggunaDao;
    }

    public Pengguna login(String username, String plainPassword) {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(plainPassword)) {
            throw new IllegalArgumentException("Username dan kata sandi wajib diisi.");
        }
        String normalizedUsername = username.trim();
        Optional<Pengguna> opt = penggunaDao.findByUsername(normalizedUsername);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Username atau kata sandi salah.");
        }
        Pengguna pengguna = opt.get();
        if (!PasswordUtil.verifyPassword(plainPassword, pengguna.getPasswordHash())) {
            throw new IllegalArgumentException("Username atau kata sandi salah.");
        }
        this.currentUser = pengguna;
        return pengguna;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Pengguna getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole());
    }

    public Pengguna requireLogin() {
        if (currentUser == null) {
            throw new IllegalStateException("Silakan login terlebih dahulu.");
        }
        return currentUser;
    }

    public void requireAdmin() {
        Pengguna user = requireLogin();
        if (!ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException("Akses ditolak. Fitur ini hanya untuk ADMIN.");
        }
    }

    public Pengguna register(String username, String plainPassword, String namaLengkap, String role) {
        String validUsername = validateUsername(username);
        String validNama = validateNamaLengkap(namaLengkap);
        String validRole = validateRole(role);
        if (ValidationUtil.isBlank(plainPassword)) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        if (penggunaDao.findByUsername(validUsername).isPresent()) {
            throw new IllegalArgumentException("Username '" + validUsername + "' sudah terdaftar.");
        }
        String hash = PasswordUtil.hashPassword(plainPassword);
        Pengguna pengguna = createPenggunaByRole(0, validUsername, hash, validNama, validRole);
        return penggunaDao.insert(pengguna);
    }

    public Pengguna updateProfil(int id, String username, String namaLengkap, String role) {
        Pengguna existing = penggunaDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pengguna dengan ID " + id + " tidak ditemukan."));

        String validUsername = validateUsername(username);
        String validNama = validateNamaLengkap(namaLengkap);
        String validRole = validateRole(role);

        Optional<Pengguna> duplicate = penggunaDao.findByUsername(validUsername);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new IllegalArgumentException("Username '" + validUsername + "' sudah digunakan pengguna lain.");
        }

        Pengguna updated = createPenggunaByRole(
                id, validUsername, existing.getPasswordHash(), validNama, validRole);
        if (!penggunaDao.update(updated)) {
            throw new IllegalStateException("Gagal memperbarui data pengguna.");
        }
        if (currentUser != null && currentUser.getId() == id) {
            currentUser = updated;
        }
        return updated;
    }

    public void ubahPassword(int penggunaId, String passwordLama, String passwordBaru) {
        Pengguna existing = penggunaDao.findById(penggunaId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Pengguna dengan ID " + penggunaId + " tidak ditemukan."));

        if (ValidationUtil.isBlank(passwordLama) || ValidationUtil.isBlank(passwordBaru)) {
            throw new IllegalArgumentException("Kata sandi lama dan baru wajib diisi.");
        }
        if (!PasswordUtil.verifyPassword(passwordLama, existing.getPasswordHash())) {
            throw new IllegalArgumentException("Kata sandi lama tidak sesuai.");
        }

        String hashBaru = PasswordUtil.hashPassword(passwordBaru);
        if (!penggunaDao.updatePassword(penggunaId, hashBaru)) {
            throw new IllegalStateException("Gagal memperbarui kata sandi.");
        }
        if (currentUser != null && currentUser.getId() == penggunaId) {
            currentUser.setPasswordHash(hashBaru);
        }
    }

    public List<Pengguna> getAllPengguna() {
        return penggunaDao.findAll();
    }

    public Optional<Pengguna> findById(int id) {
        return penggunaDao.findById(id);
    }

    private Pengguna createPenggunaByRole(int id, String username, String passwordHash,
            String namaLengkap, String role) {
        if (ROLE_ADMIN.equals(role)) {
            return new Admin(id, username, passwordHash, namaLengkap);
        }
        return new Kasir(id, username, passwordHash, namaLengkap);
    }

    private String validateUsername(String username) {
        if (ValidationUtil.isBlank(username)) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        String trimmed = username.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Username maksimal 50 karakter.");
        }
        return trimmed;
    }

    private String validateNamaLengkap(String namaLengkap) {
        if (ValidationUtil.isBlank(namaLengkap)) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        String trimmed = namaLengkap.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Nama lengkap maksimal 100 karakter.");
        }
        return trimmed;
    }

    private String validateRole(String role) {
        if (ValidationUtil.isBlank(role)) {
            throw new IllegalArgumentException("Role wajib diisi.");
        }
        String normalized = role.trim().toUpperCase();
        if (!ROLE_ADMIN.equals(normalized) && !ROLE_KASIR.equals(normalized)) {
            throw new IllegalArgumentException("Role harus ADMIN atau KASIR.");
        }
        return normalized;
    }
}