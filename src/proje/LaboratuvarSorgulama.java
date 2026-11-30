package proje;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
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
        if (rezervasyonlar == null || ekipmanKodu == null || ekipmanKodu.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String aranan = ekipmanKodu.trim();
        return rezervasyonlar.stream()
                .filter(r -> r != null && r.getEkipmanKodu() != null && r.getEkipmanKodu().equalsIgnoreCase(aranan))
                .collect(Collectors.toList());
    }

    public static List<Rezervasyon> ogrenciNoyaGoreAra(List<Rezervasyon> rezervasyonlar, String ogrenciNo) {
        if (rezervasyonlar == null || ogrenciNo == null || ogrenciNo.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String aranan = ogrenciNo.trim();
        return rezervasyonlar.stream()
                .filter(r -> r != null && r.getOgrenciNo() != null && r.getOgrenciNo().equalsIgnoreCase(aranan))
                .collect(Collectors.toList());
    }

    public static List<Rezervasyon> guneGoreAra(List<Rezervasyon> rezervasyonlar, LocalDate gun) {
        if (rezervasyonlar == null || gun == null) {
            return new ArrayList<>();
        }
        return rezervasyonlar.stream()
                .filter(r -> r != null && gun.equals(r.getTarih()))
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

        List<Rezervasyon> oGunkuRezervasyonlar = (tumRezervasyonlar == null)
                ? new ArrayList<>()
                : tumRezervasyonlar.stream()
                        .filter(r -> r != null && r.getEkipmanKodu() != null
                                && r.getEkipmanKodu().equalsIgnoreCase(ekipman.getEkipmanKodu()))
                        .filter(r -> gun.equals(r.getTarih()))
                        .collect(Collectors.toList());

        for (ZamanDilimi dilim : ekipman.getGunlukZamanDilimleri()) {
            if (dilim == null || dilim.getBaslangic() == null || dilim.getBitis() == null) {
                continue;
            }
            boolean cakismaVar = false;

            for (Rezervasyon rez : oGunkuRezervasyonlar) {
                if (rez.getBaslangic() == null || rez.getBitis() == null) {
                    continue;
                }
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

        if (rezervasyonlar == null) {
            return new ArrayList<>();
        }

        return rezervasyonlar.stream()
                .filter(r -> r != null)
                .filter(r -> ekipmanKodu == null || ekipmanKodu.isBlank() ||
                        (r.getEkipmanKodu() != null && r.getEkipmanKodu().equalsIgnoreCase(ekipmanKodu.trim())))
                .filter(r -> ogrenciNo == null || ogrenciNo.isBlank() ||
                        (r.getOgrenciNo() != null && r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim())))
                .filter(r -> gun == null || gun.equals(r.getTarih()))
                .collect(Collectors.toList());
    }

    // --- EK ARAMA METOTLARI ---

    public static List<Ekipman> ekipmanAdinaGoreAra(List<Ekipman> ekipmanlar, String arananAd) {
        if (ekipmanlar == null || arananAd == null || arananAd.isBlank()) {
            return new ArrayList<>();
        }
        String kucukAd = arananAd.trim().toLowerCase();
        return ekipmanlar.stream()
                .filter(e -> e != null && e.getAd() != null && e.getAd().toLowerCase().contains(kucukAd))
                .collect(Collectors.toList());
    }

    public static Ekipman kodIleEkipmanBul(List<Ekipman> ekipmanlar, String ekipmanKodu) {
        if (ekipmanlar == null || ekipmanKodu == null || ekipmanKodu.isBlank()) {
            return null;
        }
        String arananKod = ekipmanKodu.trim();
        return ekipmanlar.stream()
                .filter(e -> e != null && e.getEkipmanKodu() != null && e.getEkipmanKodu().equalsIgnoreCase(arananKod))
                .findFirst()
                .orElse(null);
    }

    public static List<Rezervasyon> saatAraliginaGoreAra(
            List<Rezervasyon> rezervasyonlar,
            LocalTime baslangic,
            LocalTime bitis) {

        if (rezervasyonlar == null || baslangic == null || bitis == null || !baslangic.isBefore(bitis)) {
            return new ArrayList<>();
        }

        return rezervasyonlar.stream()
                .filter(r -> r != null && r.getBaslangic() != null && r.getBitis() != null)
                .filter(r -> baslangic.isBefore(r.getBitis()) && r.getBaslangic().isBefore(bitis))
                .collect(Collectors.toList());
    }

    public static List<Rezervasyon> detayliAraVeSirala(
            List<Rezervasyon> rezervasyonlar,
            String ekipmanKodu,
            String ogrenciNo,
            LocalDate gun,
            LocalTime baslangic,
            LocalTime bitis) {

        if (rezervasyonlar == null) {
            return new ArrayList<>();
        }

        return rezervasyonlar.stream()
                .filter(r -> r != null)
                .filter(r -> ekipmanKodu == null || ekipmanKodu.isBlank() ||
                        (r.getEkipmanKodu() != null && r.getEkipmanKodu().equalsIgnoreCase(ekipmanKodu.trim())))
                .filter(r -> ogrenciNo == null || ogrenciNo.isBlank() ||
                        (r.getOgrenciNo() != null && r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim())))
                .filter(r -> gun == null || gun.equals(r.getTarih()))
                .filter(r -> {
                    if (baslangic == null && bitis == null) {
                        return true;
                    }
                    if (r.getBaslangic() == null || r.getBitis() == null) {
                        return false;
                    }
                    LocalTime aramaBas = (baslangic != null) ? baslangic : LocalTime.MIN;
                    LocalTime aramaBit = (bitis != null) ? bitis : LocalTime.MAX;
                    if (!aramaBas.isBefore(aramaBit)) {
                        return false;
                    }
                    return aramaBas.isBefore(r.getBitis()) && r.getBaslangic().isBefore(aramaBit);
                })
                .sorted(Comparator
                        .comparing(Rezervasyon::getTarih, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Rezervasyon::getBaslangic, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Rezervasyon::getEkipmanKodu, Comparator.nullsLast(String::compareToIgnoreCase)))
                .collect(Collectors.toList());
    }
}