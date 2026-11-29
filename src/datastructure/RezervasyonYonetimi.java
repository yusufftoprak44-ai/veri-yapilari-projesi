package datastructure;

import java.util.LinkedList;
import model.Rezervasyon;

public class RezervasyonYonetimi {
    private LinkedList<Rezervasyon> liste;
    private int sayac;

    public RezervasyonYonetimi() {
        this.liste = new LinkedList<>();
        this.sayac = 0;
    }

    public boolean cakismaVarMi(String ekipmanKodu, String tarih, String saatDilimi) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu) && temp.getTarih().equals(tarih)
                    && temp.getSaatDilimi().equals(saatDilimi)) {
                return true;
            }
        }

        return false;
    }

    public boolean rezervasyonEkle(String ogrenciNo, String ekipmanKodu, String tarih, String saatDilimi) {
        if (cakismaVarMi(ekipmanKodu, tarih, saatDilimi)) {
            System.err.println("Aynı ekipman aynı saat diliminde iki kez rezerve edilemez.");
            return false;
        }

        String rezervasyonId = "R-" + this.sayac;
        this.sayac++;
        Rezervasyon r = new Rezervasyon(rezervasyonId, ogrenciNo, ekipmanKodu, tarih, saatDilimi);

        this.liste.add(r);

        return true;
    }

    public boolean rezervasyonSil(String rezervasyonId) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = this.liste.get(i);

            if (temp.getRezervasyonId().equals(rezervasyonId)) {
                this.liste.remove(i);
                return true;
            }
        }

        return false;
    }

    public boolean rezervasyonGuncelle(String rezervasyonId, String ogrenciNo, String ekipmanKodu, String tarih,
            String saatDilimi) {
        Rezervasyon eskiKayit = rezervasyonIdGoreAra(rezervasyonId);

        if (eskiKayit == null) {
            System.out.println("Güncellenecek rezervasyon bulunamadı.");
            return false;
        }

        if (eskiKayit.getEkipmanKodu().equals(ekipmanKodu) && eskiKayit.getTarih().equals(tarih)
                && eskiKayit.getSaatDilimi().equals(saatDilimi)) {
            eskiKayit.setOgrenciNo(ogrenciNo);
            return true;
        }

        if (cakismaVarMi(ekipmanKodu, tarih, saatDilimi)) {
            System.out.println("Güncellemeye çalıştığınız bilgiler başka bir rezervasyon ile çakışıyor");

            return false;
        } else {
            eskiKayit.setOgrenciNo(ogrenciNo);
            eskiKayit.setEkipmanKodu(ekipmanKodu);
            eskiKayit.setTarih(tarih);
            eskiKayit.setSaatDilimi(saatDilimi);

            return true;
        }
    }

    public boolean ekipmaninRezervasyonuVarMi(String ekipmanKodu) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu)) {
                return true;
            }
        }

        return false;
    }

    public LinkedList<Rezervasyon> tumRezervasyonlariGetir() {
        return new LinkedList<>(this.liste);
    }

    public Rezervasyon rezervasyonIdGoreAra(String rezervasyonId) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getRezervasyonId().equals(rezervasyonId)) {
                return temp;
            }
        }

        return null;
    }

    public LinkedList<Rezervasyon> ogrenciyeGoreAra(String ogrenciNo) {
        LinkedList<Rezervasyon> bulunanlar = new LinkedList<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getOgrenciNo().equals(ogrenciNo)) {
                bulunanlar.add(temp);
            }
        }

        return bulunanlar;
    }

    public LinkedList<Rezervasyon> ekipmanaGoreAra(String ekipmanKodu) {
        LinkedList<Rezervasyon> bulunanlar = new LinkedList<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu)) {
                bulunanlar.add(temp);
            }
        }

        return bulunanlar;
    }

    public LinkedList<Rezervasyon> guneGoreAra(String tarih) {
        LinkedList<Rezervasyon> bulunanlar = new LinkedList<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.size(); i++) {
            temp = liste.get(i);

            if (temp.getTarih().equals(tarih)) {
                bulunanlar.add(temp);
            }
        }

        return bulunanlar;
    }

    public void tumRezervasyonlariYazdir() {
        if (this.liste.size() == 0) {
            System.out.println("Liste boş");
            return;
        }

        for (int i = 0; i < this.liste.size(); i++) {
            System.out.println("Eleman " + (i + 1));
            System.out.println(this.liste.get(i));
        }
    }
}