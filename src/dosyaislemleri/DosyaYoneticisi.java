package dosyaislemleri;

import datastructure.BagliListe;
import model.Ekipman;
import model.Rezervasyon;
import model.ZamanDilimi;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DosyaYoneticisi {

    public static void dosyadanYukle(Path dosyaYolu, BagliListe<Ekipman> ekipmanlar,
                                     BagliListe<Rezervasyon> rezervasyonlar) throws IOException {
        ekipmanlar.temizle();
        rezervasyonlar.temizle();
        if (!Files.exists(dosyaYolu)) {
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }
                String[] p = satir.split("\\|", -1);
                if ("EKP".equals(p[0]) && p.length >= 5) {
                    List<ZamanDilimi> dilimler = dilimleriCoz(p[4]);
                    ekipmanlar.ekle(new Ekipman(p[1], p[2], p[3], dilimler));
                } else if ("REZ".equals(p[0]) && p.length >= 7) {
                    rezervasyonlar.ekle(new Rezervasyon(
                            p[1],
                            p[2],
                            p[3],
                            LocalDate.parse(p[4]),
                            LocalTime.parse(p[5]),
                            LocalTime.parse(p[6])
                    ));
                }
            }
        }
    }

    public static void dosyayaKaydet(Path dosyaYolu, BagliListe<Ekipman> ekipmanlar,
                                     BagliListe<Rezervasyon> rezervasyonlar) throws IOException {
        if (dosyaYolu.getParent() != null) {
            Files.createDirectories(dosyaYolu.getParent());
        }
        try (BufferedWriter bw = Files.newBufferedWriter(
                dosyaYolu,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (int i = 0; i < ekipmanlar.boyut(); i++) {
                Ekipman e = ekipmanlar.getir(i);
                bw.write("EKP|" + e.getEkipmanKodu() + "|" + e.getEkipmanAdi() + "|" + e.getKategori() + "|" + dilimleriBirlestir(e.getGunlukDilimler()));
                bw.newLine();
            }
            for (int i = 0; i < rezervasyonlar.boyut(); i++) {
                Rezervasyon r = rezervasyonlar.getir(i);
                bw.write("REZ|" + r.getRezervasyonId() + "|" + r.getOgrenciNo() + "|" + r.getEkipmanKodu()
                        + "|" + r.getTarih() + "|" + r.getBaslangic() + "|" + r.getBitis());
                bw.newLine();
            }
        }
    }

    private static List<ZamanDilimi> dilimleriCoz(String ham) {
        List<ZamanDilimi> liste = new ArrayList<>();
        if (ham == null || ham.isBlank()) {
            return liste;
        }
        for (String parca : ham.split(",")) {
            String[] s = parca.trim().split("-");
            if (s.length == 2) {
                liste.add(new ZamanDilimi(LocalTime.parse(s[0]), LocalTime.parse(s[1])));
            }
        }
        return liste;
    }

    private static String dilimleriBirlestir(List<ZamanDilimi> dilimler) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dilimler.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(dilimler.get(i).getBaslangic()).append("-").append(dilimler.get(i).getBitis());
        }
        return sb.toString();
    }
}
