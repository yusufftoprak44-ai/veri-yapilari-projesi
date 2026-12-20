package service;

import datastructure.BagliListe;
import model.Ekipman;
import model.Rezervasyon;
import model.ZamanDilimi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LabYonetim {
    public static final String[] KATEGORILER = {
        "Elektronik", "Bilgisayar", "Ölçüm Cihazı", "Mekanik", "Optik", "Genel"
    };

    private BagliListe<Ekipman> ekipmanlar;
    private BagliListe<Rezervasyon> rezervasyonlar;
    private int rezSayac;

    public LabYonetim() {
        this.ekipmanlar = new BagliListe<>();
        this.rezervasyonlar = new BagliListe<>();
        this.rezSayac = 1;
    }

    public static List<ZamanDilimi> varsayilanDilimler() {
        List<ZamanDilimi> liste = new ArrayList<>();
        for (int saat = 9; saat < 17; saat++) {
            liste.add(new ZamanDilimi(LocalTime.of(saat, 0), LocalTime.of(saat + 1, 0)));
        }
        return liste;
    }

    public BagliListe<Ekipman> getEkipmanlar() {
        return ekipmanlar;
    }

    public BagliListe<Rezervasyon> getRezervasyonlar() {
        return rezervasyonlar;
    }

    public void sayaciGuncelle() {
        int max = 0;
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            String id = rezervasyonlar.getir(i).getRezervasyonId();
            if (id != null && id.startsWith("R-")) {
                try {
                    int n = Integer.parseInt(id.substring(2));
                    if (n > max) {
                        max = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        this.rezSayac = max + 1;
    }

    public Ekipman ekipmanBul(String ekipmanKodu) {
        if (ekipmanKodu == null || ekipmanKodu.isBlank()) {
            return null;
        }
        String aranan = ekipmanKodu.trim();
        for (int i = 0; i < ekipmanlar.boyut(); i++) {
            Ekipman e = ekipmanlar.getir(i);
            if (e.getEkipmanKodu().equalsIgnoreCase(aranan)) {
                return e;
            }
        }
        return null;
    }

    public String ekipmanEkle(String kod, String ad, String kategori, List<ZamanDilimi> dilimler) {
        if (kod == null || kod.isBlank() || ad == null || ad.isBlank()) {
            return "Ekipman kodu ve adı boş olamaz.";
        }
        if (ekipmanBul(kod) != null) {
            return "Bu koda sahip bir ekipman zaten var.";
        }
        String kat = (kategori == null || kategori.isBlank()) ? "Genel" : kategori.trim();
        List<ZamanDilimi> kullanilacak = (dilimler == null || dilimler.isEmpty()) ? varsayilanDilimler() : dilimler;
        ekipmanlar.ekle(new Ekipman(kod.trim(), ad.trim(), kat, kullanilacak));
        return null;
    }

    public String ekipmanGuncelle(String kod, String yeniAd, String yeniKategori, List<ZamanDilimi> yeniDilimler) {
        Ekipman e = ekipmanBul(kod);
        if (e == null) {
            return "Güncellenecek ekipman bulunamadı.";
        }
        if (yeniAd != null && !yeniAd.isBlank()) {
            e.setEkipmanAdi(yeniAd.trim());
        }
        if (yeniKategori != null && !yeniKategori.isBlank()) {
            e.setKategori(yeniKategori.trim());
        }
        if (yeniDilimler != null && !yeniDilimler.isEmpty()) {
            e.setGunlukDilimler(yeniDilimler);
        }
        return null;
    }

    public boolean ekipmaninRezervasyonuVarMi(String ekipmanKodu) {
        if (ekipmanKodu == null) {
            return false;
        }
        String aranan = ekipmanKodu.trim();
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            if (rezervasyonlar.getir(i).getEkipmanKodu().equalsIgnoreCase(aranan)) {
                return true;
            }
        }
        return false;
    }

    public String ekipmanSil(String kod) {
        if (ekipmaninRezervasyonuVarMi(kod)) {
            return "Bu ekipmana ait aktif rezervasyon var, önce rezervasyonları silin.";
        }
        for (int i = 0; i < ekipmanlar.boyut(); i++) {
            if (ekipmanlar.getir(i).getEkipmanKodu().equalsIgnoreCase(kod.trim())) {
                ekipmanlar.indeksIleSil(i);
                return null;
            }
        }
        return "Silinecek ekipman bulunamadı.";
    }

    public Rezervasyon rezervasyonBul(String rezId) {
        if (rezId == null || rezId.isBlank()) {
            return null;
        }
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            Rezervasyon r = rezervasyonlar.getir(i);
            if (r.getRezervasyonId().equalsIgnoreCase(rezId.trim())) {
                return r;
            }
        }
        return null;
    }

    public boolean cakismaVarMi(String ekipmanKodu, LocalDate tarih, LocalTime bas, LocalTime bit, String haricRezId) {
        if (ekipmanKodu == null || tarih == null || bas == null || bit == null) {
            return false;
        }
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            Rezervasyon r = rezervasyonlar.getir(i);
            if (haricRezId != null && r.getRezervasyonId().equalsIgnoreCase(haricRezId)) {
                continue;
            }
            if (r.getEkipmanKodu().equalsIgnoreCase(ekipmanKodu.trim()) && r.getTarih().equals(tarih)) {
                if (bas.isBefore(r.getBitis()) && r.getBaslangic().isBefore(bit)) {
                    return true;
                }
            }
        }
        return false;
    }

    public String rezervasyonEkle(String ogrenciNo, String ekipmanKodu, LocalDate tarih, LocalTime bas, LocalTime bit) {
        if (ogrenciNo == null || ogrenciNo.isBlank() || ekipmanKodu == null || ekipmanKodu.isBlank()) {
            return "Öğrenci numarası ve ekipman kodu girilmeli.";
        }
        if (tarih == null || bas == null || bit == null || !bas.isBefore(bit)) {
            return "Tarih ve saat aralığı geçerli değil.";
        }
        if (ekipmanBul(ekipmanKodu) == null) {
            return "Belirtilen ekipman sistemde kayıtlı değil.";
        }
        if (cakismaVarMi(ekipmanKodu, tarih, bas, bit, null)) {
            return "Bu ekipman seçilen tarih ve saat aralığında zaten rezerve edilmiş.";
        }
        String id = "R-" + rezSayac++;
        rezervasyonlar.ekle(new Rezervasyon(id, ogrenciNo.trim(), ekipmanKodu.trim(), tarih, bas, bit));
        return null;
    }

    public String rezervasyonGuncelle(String rezId, String yeniOgrenciNo, String yeniEkipmanKodu,
                                      LocalDate yeniTarih, LocalTime yeniBas, LocalTime yeniBit) {
        Rezervasyon eski = rezervasyonBul(rezId);
        if (eski == null) {
            return "Güncellenecek rezervasyon bulunamadı.";
        }
        if (yeniOgrenciNo == null || yeniOgrenciNo.isBlank() || yeniEkipmanKodu == null || yeniEkipmanKodu.isBlank()) {
            return "Öğrenci numarası ve ekipman kodu boş bırakılamaz.";
        }
        if (yeniTarih == null || yeniBas == null || yeniBit == null || !yeniBas.isBefore(yeniBit)) {
            return "Geçerli bir tarih ve saat aralığı seçin.";
        }
        if (ekipmanBul(yeniEkipmanKodu) == null) {
            return "Seçilen ekipman sistemde bulunamadı.";
        }
        if (cakismaVarMi(yeniEkipmanKodu, yeniTarih, yeniBas, yeniBit, eski.getRezervasyonId())) {
            return "Yeni saat aralığı başka bir rezervasyonla çakışıyor, eski kayıt korundu.";
        }
        eski.setOgrenciNo(yeniOgrenciNo.trim());
        eski.setEkipmanKodu(yeniEkipmanKodu.trim());
        eski.setTarih(yeniTarih);
        eski.setBaslangic(yeniBas);
        eski.setBitis(yeniBit);
        return null;
    }

    public String rezervasyonSil(String rezId) {
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            if (rezervasyonlar.getir(i).getRezervasyonId().equalsIgnoreCase(rezId.trim())) {
                rezervasyonlar.indeksIleSil(i);
                return null;
            }
        }
        return "Silinecek rezervasyon bulunamadı.";
    }

    public List<ZamanDilimi> bosDilimleriGetir(String ekipmanKodu, LocalDate gun) {
        List<ZamanDilimi> boslar = new ArrayList<>();
        Ekipman e = ekipmanBul(ekipmanKodu);
        if (e == null || gun == null) {
            return boslar;
        }
        for (ZamanDilimi d : varsayilanDilimler()) {
            if (!cakismaVarMi(ekipmanKodu, gun, d.getBaslangic(), d.getBitis(), null)) {
                boslar.add(d);
            }
        }
        return boslar;
    }

    public List<Rezervasyon> filtrele(String ekipmanKodu, String ekipmanAdi, String kategori,
                                      String ogrenciNo, LocalDate gun, LocalTime bas, LocalTime bit) {
        java.util.Locale tr = new java.util.Locale("tr", "TR");
        List<Rezervasyon> sonuc = new ArrayList<>();
        for (int i = 0; i < rezervasyonlar.boyut(); i++) {
            Rezervasyon r = rezervasyonlar.getir(i);
            Ekipman e = ekipmanBul(r.getEkipmanKodu());
            boolean uyuyor = true;

            if (ekipmanKodu != null && !ekipmanKodu.isBlank()) {
                String aranan = ekipmanKodu.trim().toLowerCase(tr);
                if (r.getEkipmanKodu() == null || !r.getEkipmanKodu().trim().toLowerCase(tr).contains(aranan)) {
                    uyuyor = false;
                }
            }
            if (ekipmanAdi != null && !ekipmanAdi.isBlank()) {
                String aranan = ekipmanAdi.trim().toLowerCase(tr);
                if (e == null || e.getEkipmanAdi() == null || !e.getEkipmanAdi().trim().toLowerCase(tr).contains(aranan)) {
                    uyuyor = false;
                }
            }
            if (kategori != null && !kategori.isBlank() && !"Tümü".equalsIgnoreCase(kategori.trim())) {
                String aranan = kategori.trim().toLowerCase(tr);
                if (e == null || e.getKategori() == null || !e.getKategori().trim().toLowerCase(tr).equals(aranan)) {
                    uyuyor = false;
                }
            }
            if (ogrenciNo != null && !ogrenciNo.isBlank()) {
                String aranan = ogrenciNo.trim().toLowerCase(tr);
                if (r.getOgrenciNo() == null || !r.getOgrenciNo().trim().toLowerCase(tr).contains(aranan)) {
                    uyuyor = false;
                }
            }
            if (gun != null && (r.getTarih() == null || !r.getTarih().equals(gun))) {
                uyuyor = false;
            }
            if (bas != null && bit != null) {
                if (r.getBaslangic() == null || r.getBitis() == null
                        || !(bas.isBefore(r.getBitis()) && r.getBaslangic().isBefore(bit))) {
                    uyuyor = false;
                }
            }

            if (uyuyor) {
                sonuc.add(r);
            }
        }
        return sonuc;
    }

    public void tariheGoreSirala() {
        rezervasyonlar.sirala(Comparator
                .comparing(Rezervasyon::getTarih)
                .thenComparing(Rezervasyon::getBaslangic));
    }

    public void ekipmanAdinaGoreSirala() {
        rezervasyonlar.sirala((r1, r2) -> {
            Ekipman e1 = ekipmanBul(r1.getEkipmanKodu());
            Ekipman e2 = ekipmanBul(r2.getEkipmanKodu());
            String a1 = (e1 != null) ? e1.getEkipmanAdi() : r1.getEkipmanKodu();
            String a2 = (e2 != null) ? e2.getEkipmanAdi() : r2.getEkipmanKodu();
            return a1.compareToIgnoreCase(a2);
        });
    }
}
