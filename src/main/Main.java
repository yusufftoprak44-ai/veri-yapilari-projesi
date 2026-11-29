package main;

import datastructure.RezervasyonYonetimi;
import model.Rezervasyon;
import java.util.LinkedList;

public class Main {
    public static void main(String[] args) {
        RezervasyonYonetimi yonetim = new RezervasyonYonetimi();

        System.out.println("=== 1. REZERVASYON EKLEME & ÇAKIŞMA TESTİ ===");
        System.out.println("Ekleme 1 (Beklenen: true) -> "
                + yonetim.rezervasyonEkle("2026001", "E-101", "2026-12-01", "10:00-11:00"));
        System.out.println("Ekleme 2 (Beklenen: true) -> "
                + yonetim.rezervasyonEkle("2026002", "E-101", "2026-12-01", "11:00-12:00"));
        System.out.println("Ekleme 3 (Beklenen: true) -> "
                + yonetim.rezervasyonEkle("2026001", "E-202", "2026-12-02", "14:00-15:00"));
        System.out.println("Çakışan Ekleme (Beklenen: false) -> "
                + yonetim.rezervasyonEkle("2026099", "E-101", "2026-12-01", "10:00-11:00"));
        System.out.println("\n--- Mevcut Liste ---");
        yonetim.tumRezervasyonlariYazdir();

        System.out.println("\n=== 2. GÜVENLİ GÜNCELLEME TESTİ ===");
        System.out.println("Çakışan Güncelleme R-0 -> R-1 saatine (Beklenen: false) -> "
                + yonetim.rezervasyonGuncelle("R-0", "2026001", "E-101", "2026-12-01", "11:00-12:00"));
        System.out.println("Aynı saatte sadece öğrenci değişimi R-0 (Beklenen: true) -> "
                + yonetim.rezervasyonGuncelle("R-0", "2026555", "E-101", "2026-12-01", "10:00-11:00"));
        System.out.println("Müsait saate güncelleme R-1 (Beklenen: true) -> "
                + yonetim.rezervasyonGuncelle("R-1", "2026002", "E-101", "2026-12-01", "15:00-16:00"));
        System.out.println("Olmayan ID güncelleme R-99 (Beklenen: false) -> "
                + yonetim.rezervasyonGuncelle("R-99", "2026002", "E-101", "2026-12-01", "16:00-17:00"));
        System.out.println("\n--- Güncelleme Sonrası Liste ---");
        yonetim.tumRezervasyonlariYazdir();

        System.out.println("\n=== 3. ARAMA VE KÖPRÜ METOTLARI TESTİ ===");
        System.out.println("ID ile Arama (R-1): " + yonetim.rezervasyonIdGoreAra("R-1"));
        System.out.println(
                "Ekipman Rezervasyonu Var Mı (E-101 - Beklenen: true): " + yonetim.ekipmaninRezervasyonuVarMi("E-101"));
        System.out.println("Ekipman Rezervasyonu Var Mı (E-999 - Beklenen: false): "
                + yonetim.ekipmaninRezervasyonuVarMi("E-999"));

        LinkedList<Rezervasyon> ogrenciSonuc = yonetim.ogrenciyeGoreAra("2026555");
        System.out.println("Öğrenci 2026555 Rezervasyon Sayısı (Beklenen: 1): " + ogrenciSonuc.size());

        LinkedList<Rezervasyon> ekipmanSonuc = yonetim.ekipmanaGoreAra("E-101");
        System.out.println("Ekipman E-101 Rezervasyon Sayısı (Beklenen: 2): " + ekipmanSonuc.size());

        LinkedList<Rezervasyon> gunSonuc = yonetim.guneGoreAra("2026-12-01");
        System.out.println("2026-12-01 Günü Rezervasyon Sayısı (Beklenen: 2): " + gunSonuc.size());

        System.out.println("\n=== 4. SİLME TESTİ ===");
        System.out.println("R-0 Silme (Beklenen: true) -> " + yonetim.rezervasyonSil("R-0"));
        System.out.println("Olmayan R-0 Tekrar Silme (Beklenen: false) -> " + yonetim.rezervasyonSil("R-0"));
        System.out.println("Silinen Saate Yeni Ekleme (Beklenen: true) -> "
                + yonetim.rezervasyonEkle("2026777", "E-101", "2026-12-01", "10:00-11:00"));
        System.out.println("\n--- Son Liste ---");
        yonetim.tumRezervasyonlariYazdir();
    }
}