package gui;

import dosyaislemleri.DosyaYoneticisi;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Ekipman;
import model.Rezervasyon;
import model.ZamanDilimi;
import service.LabYonetim;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AnaEkran {
    private static final Path VERI_DOSYASI = Paths.get("veriler.lab");

    private final LabYonetim yonetim = new LabYonetim();
    private TableView<Ekipman> ekipmanTablosu;
    private TableView<Rezervasyon> rezTablosu;
    private Label durumLabel;

    public void baslat(Stage stage) {
        durumLabel = new Label("Hazır");
        durumLabel.getStyleClass().add("durum-yazi");

        try {
            DosyaYoneticisi.dosyadanYukle(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
            yonetim.sayaciGuncelle();
            durumLabel.setText("Yüklendi: " + VERI_DOSYASI);
        } catch (IOException ex) {
            uyari("Dosya okuma hatası: " + ex.getMessage());
        }

        Label baslik = new Label("Laboratuvar Ekipmanı Rezervasyon Sistemi");
        baslik.getStyleClass().add("baslik-yazi");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button btnYukle = new Button("Dosyadan Yükle");
        btnYukle.getStyleClass().add("btn-ikincil");
        Button btnKaydet = new Button("Kaydet");
        btnKaydet.getStyleClass().add("btn-yesil");

        btnYukle.setOnAction(e -> {
            try {
                DosyaYoneticisi.dosyadanYukle(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
                yonetim.sayaciGuncelle();
                tablolariYenile();
                durumLabel.setText("Veriler dosyadan yenilendi.");
            } catch (IOException ex) {
                uyari("Yükleme hatası: " + ex.getMessage());
            }
        });
        btnKaydet.setOnAction(e -> kaydet());

        VBox baslikKutusu = new VBox(2, baslik, durumLabel);
        HBox ustBar = new HBox(12, baslikKutusu, bosluk, btnYukle, btnKaydet);
        ustBar.getStyleClass().add("ust-bar");
        ustBar.setAlignment(Pos.CENTER_LEFT);

        TabPane sekmeler = new TabPane();
        sekmeler.getTabs().addAll(
                new Tab("Ekipmanlar", ekipmanPaneli()),
                new Tab("Rezervasyonlar", rezervasyonPaneli()),
                new Tab("Sorgula / Boş Dilim", sorgulamaPaneli())
        );
        for (Tab t : sekmeler.getTabs()) {
            t.setClosable(false);
        }

        BorderPane kok = new BorderPane();
        kok.setTop(ustBar);
        kok.setCenter(sekmeler);

        tablolariYenile();

        Scene scene = new Scene(kok, 1020, 650);
        String css = getClass().getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Laboratuvar Ekipmanı Rezervasyon Sistemi");
        stage.setScene(scene);
        stage.show();
    }

    private VBox ekipmanPaneli() {
        ekipmanTablosu = new TableView<>();
        TableColumn<Ekipman, String> cKod = new TableColumn<>("Kod");
        cKod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanKodu()));
        TableColumn<Ekipman, String> cAd = new TableColumn<>("Ekipman Adı");
        cAd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanAdi()));
        TableColumn<Ekipman, String> cKat = new TableColumn<>("Kategori");
        cKat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKategori()));
        TableColumn<Ekipman, String> cDilim = new TableColumn<>("Günlük Dilimler");
        cDilim.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGunlukDilimler().toString()));
        ekipmanTablosu.getColumns().addAll(cKod, cAd, cKat, cDilim);
        ekipmanTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(ekipmanTablosu, Priority.ALWAYS);

        TextField txtKod = new TextField();
        txtKod.setPromptText("Örn: OSL-01");
        TextField txtAd = new TextField();
        txtAd.setPromptText("Ekipman adı");
        TextField txtKat = new TextField();
        txtKat.setPromptText("Örn: Elektronik");
        TextField txtDilim = new TextField("09:00-11:00,11:00-13:00,13:00-15:00,15:00-17:00");
        txtDilim.setPrefWidth(320);

        Button btnEkle = new Button("Ekle");
        btnEkle.getStyleClass().add("btn-yesil");
        Button btnGuncelle = new Button("Güncelle");
        Button btnSil = new Button("Sil");
        btnSil.getStyleClass().add("btn-tehlike");

        btnEkle.setOnAction(e -> {
            try {
                String hata = yonetim.ekipmanEkle(txtKod.getText(), txtAd.getText(), txtKat.getText(), dilimleriAl(txtDilim.getText()));
                if (hata != null) {
                    uyari(hata);
                } else {
                    tablolariYenile();
                    kaydet();
                }
            } catch (Exception ex) {
                uyari("Saat dilimi formatı hatalı (örnek: 09:00-11:00,11:00-13:00).");
            }
        });

        btnGuncelle.setOnAction(e -> {
            try {
                String hata = yonetim.ekipmanGuncelle(txtKod.getText(), txtAd.getText(), txtKat.getText(), dilimleriAl(txtDilim.getText()));
                if (hata != null) {
                    uyari(hata);
                } else {
                    tablolariYenile();
                    kaydet();
                }
            } catch (Exception ex) {
                uyari("Saat dilimi formatı hatalı.");
            }
        });

        btnSil.setOnAction(e -> {
            Ekipman secili = ekipmanTablosu.getSelectionModel().getSelectedItem();
            String kod = (secili != null) ? secili.getEkipmanKodu() : txtKod.getText();
            String hata = yonetim.ekipmanSil(kod);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                kaydet();
            }
        });

        ekipmanTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                txtKod.setText(yeni.getEkipmanKodu());
                txtAd.setText(yeni.getEkipmanAdi());
                txtKat.setText(yeni.getKategori());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Kod:"), txtKod, new Label("Ad:"), txtAd);
        form.addRow(1, new Label("Kategori:"), txtKat, new Label("Dilimler:"), txtDilim);

        HBox butonlar = new HBox(8, btnEkle, btnGuncelle, btnSil);
        VBox kart = new VBox(12, form, butonlar);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, ekipmanTablosu);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private VBox rezervasyonPaneli() {
        rezTablosu = new TableView<>();
        TableColumn<Rezervasyon, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRezervasyonId()));
        TableColumn<Rezervasyon, String> cOgr = new TableColumn<>("Öğrenci No");
        cOgr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOgrenciNo()));
        TableColumn<Rezervasyon, String> cEkip = new TableColumn<>("Ekipman");
        cEkip.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanKodu()));
        TableColumn<Rezervasyon, String> cTarih = new TableColumn<>("Tarih");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTarih().toString()));
        TableColumn<Rezervasyon, String> cSaat = new TableColumn<>("Saat");
        cSaat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBaslangic() + "-" + d.getValue().getBitis()));
        rezTablosu.getColumns().addAll(cId, cOgr, cEkip, cTarih, cSaat);
        rezTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(rezTablosu, Priority.ALWAYS);

        TextField txtOgr = new TextField();
        txtOgr.setPromptText("Öğrenci no");
        TextField txtEkip = new TextField();
        txtEkip.setPromptText("Ekipman kodu");
        DatePicker dpTarih = new DatePicker(LocalDate.now());
        TextField txtBas = new TextField("09:00");
        txtBas.setPrefWidth(90);
        TextField txtBit = new TextField("11:00");
        txtBit.setPrefWidth(90);

        Button btnEkle = new Button("Oluştur");
        btnEkle.getStyleClass().add("btn-yesil");
        Button btnGuncelle = new Button("Seçiliyi Güncelle");
        Button btnSil = new Button("Seçiliyi Sil");
        btnSil.getStyleClass().add("btn-tehlike");
        Button btnTarihSirala = new Button("Tarihe Göre Sırala");
        btnTarihSirala.getStyleClass().add("btn-ikincil");
        Button btnAdSirala = new Button("Ekipman Adına Göre Sırala");
        btnAdSirala.getStyleClass().add("btn-ikincil");

        btnEkle.setOnAction(e -> {
            try {
                String hata = yonetim.rezervasyonEkle(
                        txtOgr.getText(),
                        txtEkip.getText(),
                        dpTarih.getValue(),
                        LocalTime.parse(txtBas.getText().trim()),
                        LocalTime.parse(txtBit.getText().trim())
                );
                if (hata != null) {
                    uyari(hata);
                } else {
                    tablolariYenile();
                    kaydet();
                }
            } catch (Exception ex) {
                uyari("Saat bilgisini SS:DD formatında girin.");
            }
        });

        btnGuncelle.setOnAction(e -> {
            Rezervasyon secili = rezTablosu.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyari("Önce tablodan bir rezervasyon seçin.");
                return;
            }
            try {
                String hata = yonetim.rezervasyonGuncelle(
                        secili.getRezervasyonId(),
                        txtOgr.getText(),
                        txtEkip.getText(),
                        dpTarih.getValue(),
                        LocalTime.parse(txtBas.getText().trim()),
                        LocalTime.parse(txtBit.getText().trim())
                );
                if (hata != null) {
                    uyari(hata);
                } else {
                    tablolariYenile();
                    kaydet();
                }
            } catch (Exception ex) {
                uyari("Saat bilgisini SS:DD formatında girin.");
            }
        });

        btnSil.setOnAction(e -> {
            Rezervasyon secili = rezTablosu.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyari("Önce silinecek rezervasyonu seçin.");
                return;
            }
            String hata = yonetim.rezervasyonSil(secili.getRezervasyonId());
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                kaydet();
            }
        });

        btnTarihSirala.setOnAction(e -> {
            yonetim.tariheGoreSirala();
            tablolariYenile();
        });

        btnAdSirala.setOnAction(e -> {
            yonetim.ekipmanAdinaGoreSirala();
            tablolariYenile();
        });

        rezTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                txtOgr.setText(yeni.getOgrenciNo());
                txtEkip.setText(yeni.getEkipmanKodu());
                dpTarih.setValue(yeni.getTarih());
                txtBas.setText(yeni.getBaslangic().toString());
                txtBit.setText(yeni.getBitis().toString());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Öğrenci No:"), txtOgr, new Label("Ekipman:"), txtEkip, new Label("Tarih:"), dpTarih);
        form.addRow(1, new Label("Başlangıç:"), txtBas, new Label("Bitiş:"), txtBit);

        Region araBosluk = new Region();
        HBox.setHgrow(araBosluk, Priority.ALWAYS);
        HBox butonlar = new HBox(8, btnEkle, btnGuncelle, btnSil, araBosluk, btnTarihSirala, btnAdSirala);

        VBox kart = new VBox(12, form, butonlar);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, rezTablosu);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private VBox sorgulamaPaneli() {
        TextField txtEkip = new TextField();
        txtEkip.setPromptText("Ekipman kodu");
        TextField txtOgr = new TextField();
        txtOgr.setPromptText("Öğrenci no");
        DatePicker dpTarih = new DatePicker();
        dpTarih.setPromptText("Tarih seçin");

        TextArea txtSonuc = new TextArea();
        txtSonuc.setEditable(false);
        VBox.setVgrow(txtSonuc, Priority.ALWAYS);

        Button btnAra = new Button("Rezervasyon Ara");
        Button btnBos = new Button("Boş Zaman Dilimlerini Göster");
        btnBos.getStyleClass().add("btn-ikincil");

        btnAra.setOnAction(e -> {
            List<Rezervasyon> bulunan = yonetim.filtrele(txtEkip.getText(), txtOgr.getText(), dpTarih.getValue());
            StringBuilder sb = new StringBuilder();
            if (bulunan.isEmpty()) {
                sb.append("Eşleşen rezervasyon bulunamadı.");
            } else {
                for (Rezervasyon r : bulunan) {
                    sb.append(r).append("\n");
                }
            }
            txtSonuc.setText(sb.toString());
        });

        btnBos.setOnAction(e -> {
            if (txtEkip.getText().isBlank() || dpTarih.getValue() == null) {
                uyari("Boş dilim sorgulamak için ekipman kodu ve tarih girin.");
                return;
            }
            List<ZamanDilimi> boslar = yonetim.bosDilimleriGetir(txtEkip.getText(), dpTarih.getValue());
            StringBuilder sb = new StringBuilder();
            if (boslar.isEmpty()) {
                sb.append("Uygun boş zaman dilimi yok.");
            } else {
                sb.append("Boş zaman dilimleri:\n");
                for (ZamanDilimi d : boslar) {
                    sb.append("- ").append(d).append("\n");
                }
            }
            txtSonuc.setText(sb.toString());
        });

        HBox filtre = new HBox(10, txtEkip, txtOgr, dpTarih, btnAra, btnBos);
        filtre.setAlignment(Pos.CENTER_LEFT);
        filtre.getStyleClass().add("kart");

        VBox kutu = new VBox(12, filtre, txtSonuc);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private List<ZamanDilimi> dilimleriAl(String metin) {
        List<ZamanDilimi> liste = new ArrayList<>();
        if (metin == null || metin.isBlank()) {
            return liste;
        }
        for (String parca : metin.split(",")) {
            String[] s = parca.trim().split("-");
            if (s.length == 2) {
                liste.add(new ZamanDilimi(LocalTime.parse(s[0].trim()), LocalTime.parse(s[1].trim())));
            }
        }
        return liste;
    }

    private void tablolariYenile() {
        ekipmanTablosu.setItems(FXCollections.observableArrayList(yonetim.getEkipmanlar().listeyeCevir()));
        rezTablosu.setItems(FXCollections.observableArrayList(yonetim.getRezervasyonlar().listeyeCevir()));
    }

    private void kaydet() {
        try {
            DosyaYoneticisi.dosyayaKaydet(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
            durumLabel.setText("Değişiklikler kaydedildi.");
        } catch (IOException ex) {
            uyari("Kaydetme hatası: " + ex.getMessage());
        }
    }

    private void uyari(String mesaj) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Uyarı");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
}
