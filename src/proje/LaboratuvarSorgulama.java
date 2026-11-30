package proje;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LaboratuvarSorgulama {

    public static class ZamanDilimi {
        private LocalTime baslangic;
        private LocalTime bitis;

        public ZamanDilimi(LocalTime baslangic, LocalTime bitis) {
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public LocalTime getBaslangic() { return baslangic; }
        public LocalTime getBitis() { return bitis; }

        @Override
        public String toString() {
            return baslangic + " - " + bitis;
        }
    }

    public static class Ekipman {
        private String ekipmanKodu;
        private String ad;
        private List<ZamanDilimi> gunlukZamanDilimleri;

        public Ekipman(String ekipmanKodu, String ad, List<ZamanDilimi> gunlukZamanDilimleri) {
            this.ekipmanKodu = ekipmanKodu;
            this.ad = ad;
            this.gunlukZamanDilimleri = gunlukZamanDilimleri;
        }

        public String getEkipmanKodu() { return ekipmanKodu; }
        public String getAd() { return ad; }
        public List<ZamanDilimi> getGunlukZamanDilimleri() { return gunlukZamanDilimleri; }
    }

    public static class Rezervasyon {
        private String ekipmanKodu;
        private String ogrenciNo;
        private LocalDate tarih;
        private LocalTime baslangic;
        private LocalTime bitis;

        public Rezervasyon(String ekipmanKodu, String ogrenciNo, LocalDate tarih, LocalTime baslangic, LocalTime bitis) {
            this.ekipmanKodu = ekipmanKodu;
            this.ogrenciNo = ogrenciNo;
            this.tarih = tarih;
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public String getEkipmanKodu() { return ekipmanKodu; }
        public String getOgrenciNo() { return ogrenciNo; }
        public LocalDate getTarih() { return tarih; }
        public LocalTime getBaslangic() { return baslangic; }
        public LocalTime getBitis() { return bitis; }
    }

    public static List<Rezervasyon> ekipmanKodunaGoreAra(List<Rezervasyon> rezervasyonlar, String ekipmanKodu) {
        if (ekipmanKodu == null || ekipmanKodu.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String aranan = ekipmanKodu.trim();
        return rezervasyonlar.stream()
                .filter(r -> r.getEkipmanKodu().equalsIgnoreCase(aranan))
                .collect(Collectors.toList());
    }

    public static List<Rezervasyon> ogrenciNoyaGoreAra(List<Rezervasyon> rezervasyonlar, String ogrenciNo) {
        if (ogrenciNo == null || ogrenciNo.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String aranan = ogrenciNo.trim();
        return rezervasyonlar.stream()
                .filter(r -> r.getOgrenciNo().equalsIgnoreCase(aranan))
                .collect(Collectors.toList());
    }

    public static List<Rezervasyon> guneGoreAra(List<Rezervasyon> rezervasyonlar, LocalDate gun) {
        if (gun == null) {
            return new ArrayList<>();
        }
        return rezervasyonlar.stream()
                .filter(r -> r.getTarih().equals(gun))
                .collect(Collectors.toList());
    }

    public static List<ZamanDilimi> bosZamanDilimleriniGetir(
            Ekipman ekipman,
            List<Rezervasyon> tumRezervasyonlar,
            LocalDate gun) {

        List<ZamanDilimi> bosDilimler = new ArrayList<>();
        if (ekipman == null || gun == null || ekipman.getGunlukZamanDilimleri() == null) {
            return bosDilimler;
        }

        List<Rezervasyon> oGunkuRezervasyonlar = tumRezervasyonlar.stream()
                .filter(r -> r.getEkipmanKodu().equalsIgnoreCase(ekipman.getEkipmanKodu()))
                .filter(r -> r.getTarih().equals(gun))
                .collect(Collectors.toList());

        for (ZamanDilimi dilim : ekipman.getGunlukZamanDilimleri()) {
            boolean cakismaVar = false;

            for (Rezervasyon rez : oGunkuRezervasyonlar) {
                boolean aralikCakisiyor = dilim.getBaslangic().isBefore(rez.getBitis()) &&
                        rez.getBaslangic().isBefore(dilim.getBitis());
                if (aralikCakisiyor) {
                    cakismaVar = true;
                    break;
                }
            }

            if (!cakismaVar) {
                bosDilimler.add(dilim);
            }
        }

        return bosDilimler;
    }

    public static List<Rezervasyon> filtreliRezervasyonAra(
            List<Rezervasyon> rezervasyonlar,
            String ekipmanKodu,
            String ogrenciNo,
            LocalDate gun) {

        return rezervasyonlar.stream()
                .filter(r -> ekipmanKodu == null || ekipmanKodu.isBlank() ||
                        r.getEkipmanKodu().equalsIgnoreCase(ekipmanKodu.trim()))
                .filter(r -> ogrenciNo == null || ogrenciNo.isBlank() ||
                        r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim()))
                .filter(r -> gun == null || r.getTarih().equals(gun))
                .collect(Collectors.toList());
    }
}
