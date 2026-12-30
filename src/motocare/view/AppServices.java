package motocare.view;

import java.util.HashMap;
import java.util.Map;
import motocare.dao.DetailServisDao;
import motocare.dao.PelangganDao;
import motocare.dao.PenggunaDao;
import motocare.dao.RestokDao;
import motocare.dao.ServisDao;
import motocare.dao.SukuCadangDao;
import motocare.dao.impl.JdbcDetailServisDao;
import motocare.dao.impl.JdbcPelangganDao;
import motocare.dao.impl.JdbcPenggunaDao;
import motocare.dao.impl.JdbcRestokDao;
import motocare.dao.impl.JdbcServisDao;
import motocare.dao.impl.JdbcSukuCadangDao;
import motocare.model.Pelanggan;
import motocare.model.Pengguna;
import motocare.model.SukuCadang;
import motocare.service.AuthService;
import motocare.service.PelangganService;
import motocare.service.RestokService;
import motocare.service.ServisService;
import motocare.service.SukuCadangService;

public final class AppServices {
    private final AuthService authService;
    private final PelangganService pelangganService;
    private final SukuCadangService sukuCadangService;
    private final RestokService restokService;
    private final ServisService servisService;

    public AppServices() {
        PenggunaDao penggunaDao = new JdbcPenggunaDao();
        PelangganDao pelangganDao = new JdbcPelangganDao();
        SukuCadangDao sukuCadangDao = new JdbcSukuCadangDao();
        ServisDao servisDao = new JdbcServisDao();
        DetailServisDao detailServisDao = new JdbcDetailServisDao();
        RestokDao restokDao = new JdbcRestokDao();

        this.authService = new AuthService(penggunaDao);
        this.pelangganService = new PelangganService(pelangganDao);
        this.sukuCadangService = new SukuCadangService(sukuCadangDao);
        this.restokService = new RestokService(restokDao, sukuCadangDao, penggunaDao);
        this.servisService = new ServisService(
            servisDao, detailServisDao, pelangganDao, sukuCadangDao, penggunaDao
        );
    }

    public AuthService getAuthService() {
        return authService;
    }

    public PelangganService getPelangganService() {
        return pelangganService;
    }

    public SukuCadangService getSukuCadangService() {
        return sukuCadangService;
    }

    public RestokService getRestokService() {
        return restokService;
    }

    public ServisService getServisService() {
        return servisService;
    }

    public Map<Integer, Pelanggan> getPelangganMap() {
        Map<Integer, Pelanggan> map = new HashMap<>();
        for (Pelanggan p : pelangganService.getAll()) {
            map.put(p.getId(), p);
        }
        return map;
    }

    public Map<Integer, SukuCadang> getSukuCadangMap() {
        Map<Integer, SukuCadang> map = new HashMap<>();
        for (SukuCadang sc : sukuCadangService.getAll()) {
            map.put(sc.getId(), sc);
        }
        return map;
    }

    public Map<Integer, Pengguna> getPenggunaMap() {
        Map<Integer, Pengguna> map = new HashMap<>();
        for (Pengguna u : authService.getAllPengguna()) {
            map.put(u.getId(), u);
        }
        return map;
    }
}

