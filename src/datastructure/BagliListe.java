package datastructure;

public class BagliListe<T> {
    private Dugum<T> bas;
    private int boyut;

    public BagliListe() {
        this.bas = null;
        boyut = 0;
    }

    public void ekle(T veri) {
        Dugum<T> yeni = new Dugum<T>(veri);

        if (this.bas == null) {
            this.bas = yeni;
        } else {
            Dugum<T> temp = this.bas;

            while (temp.sonraki != null) {
                temp = temp.sonraki;
            }

            temp.sonraki = yeni;
        }

        this.boyut++;
    }

    public T getir(int indeks) {
        if (indeks + 1 > this.boyut || indeks < 0) {
            System.err.println("İndeks yanlış girilmiş");
            return null;
        }

        Dugum<T> temp = this.bas;

        while (indeks > 0) {
            temp = temp.sonraki;
            indeks--;
        }

        return temp.veri;
    }

    public boolean indeksIleSil(int indeks) {
        if (indeks + 1 > this.boyut || indeks < 0) {
            System.err.println("İndeks yanlış girilmiş");
            return false;
        }

        if (indeks == 0) {
            this.bas = this.bas.sonraki;
        } else {
            Dugum<T> onceki = this.bas;
            Dugum<T> temp = this.bas.sonraki;
            indeks--;

            while (indeks > 0) {
                onceki = temp;
                temp = temp.sonraki;
                indeks--;
            }

            onceki.sonraki = temp.sonraki;
        }

        this.boyut--;
        return true;
    }

    public boolean nesneIleSil(T silinecek) {
        Dugum<T> temp = this.bas;
        int indeks = 0;

        while (indeks < this.boyut) {
            if (temp.veri.equals(silinecek)) {
                indeksIleSil(indeks);
                return true;
            }

            temp = temp.sonraki;
            indeks++;
        }

        return false;
    }

    public int boyut() {
        return this.boyut;
    }

    public boolean bosMu() {
        if (boyut == 0)
            return true;
        return false;
    }

    public void temizle() {
        this.bas = null;
        this.boyut = 0;
    }
}
