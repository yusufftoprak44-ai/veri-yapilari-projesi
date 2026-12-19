package datastructure;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BagliListe<T> {
    private Dugum<T> bas;
    private int boyut;

    public BagliListe() {
        this.bas = null;
        this.boyut = 0;
    }

    public void ekle(T veri) {
        Dugum<T> yeni = new Dugum<>(veri);
        if (bas == null) {
            bas = yeni;
        } else {
            Dugum<T> temp = bas;
            while (temp.sonraki != null) {
                temp = temp.sonraki;
            }
            temp.sonraki = yeni;
        }
        boyut++;
    }

    public T getir(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            return null;
        }
        Dugum<T> temp = bas;
        for (int i = 0; i < indeks; i++) {
            temp = temp.sonraki;
        }
        return temp.veri;
    }

    public boolean indeksIleSil(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            return false;
        }
        if (indeks == 0) {
            bas = bas.sonraki;
        } else {
            Dugum<T> onceki = bas;
            for (int i = 0; i < indeks - 1; i++) {
                onceki = onceki.sonraki;
            }
            onceki.sonraki = onceki.sonraki.sonraki;
        }
        boyut--;
        return true;
    }

    public boolean nesneIleSil(T silinecek) {
        Dugum<T> temp = bas;
        int indeks = 0;
        while (temp != null) {
            if (temp.veri.equals(silinecek)) {
                return indeksIleSil(indeks);
            }
            temp = temp.sonraki;
            indeks++;
        }
        return false;
    }

    public void sirala(Comparator<T> karsilastirici) {
        if (boyut < 2) {
            return;
        }
        boolean degisti;
        do {
            degisti = false;
            Dugum<T> mevcut = bas;
            while (mevcut != null && mevcut.sonraki != null) {
                if (karsilastirici.compare(mevcut.veri, mevcut.sonraki.veri) > 0) {
                    T gecici = mevcut.veri;
                    mevcut.veri = mevcut.sonraki.veri;
                    mevcut.sonraki.veri = gecici;
                    degisti = true;
                }
                mevcut = mevcut.sonraki;
            }
        } while (degisti);
    }

    public List<T> listeyeCevir() {
        List<T> sonuc = new ArrayList<>();
        Dugum<T> temp = bas;
        while (temp != null) {
            sonuc.add(temp.veri);
            temp = temp.sonraki;
        }
        return sonuc;
    }

    public int boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public void temizle() {
        bas = null;
        boyut = 0;
    }
}
