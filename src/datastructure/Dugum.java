package datastructure;

public class Dugum<T> {
    public T veri;
    public Dugum<T> sonraki;

    public Dugum(T veri) {
        this.veri = veri;
        this.sonraki = null;
    }
}
