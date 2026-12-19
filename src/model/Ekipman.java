package model;

import java.util.ArrayList;
import java.util.List;

public class Ekipman {
    private String ekipmanKodu;
    private String ekipmanAdi;
    private String kategori;
    private List<ZamanDilimi> gunlukDilimler;

    public Ekipman(String ekipmanKodu, String ekipmanAdi, String kategori, List<ZamanDilimi> gunlukDilimler) {
        this.ekipmanKodu = ekipmanKodu;
        this.ekipmanAdi = ekipmanAdi;
        this.kategori = kategori;
        this.gunlukDilimler = (gunlukDilimler != null) ? new ArrayList<>(gunlukDilimler) : new ArrayList<>();
    }

    public String getEkipmanKodu() {
        return ekipmanKodu;
    }

    public void setEkipmanKodu(String ekipmanKodu) {
        this.ekipmanKodu = ekipmanKodu;
    }

    public String getEkipmanAdi() {
        return ekipmanAdi;
    }

    public void setEkipmanAdi(String ekipmanAdi) {
        this.ekipmanAdi = ekipmanAdi;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public List<ZamanDilimi> getGunlukDilimler() {
        return gunlukDilimler;
    }

    public void setGunlukDilimler(List<ZamanDilimi> gunlukDilimler) {
        this.gunlukDilimler = (gunlukDilimler != null) ? new ArrayList<>(gunlukDilimler) : new ArrayList<>();
    }

    @Override
    public String toString() {
        return ekipmanKodu + " - " + ekipmanAdi + " (" + kategori + ")";
    }
}
