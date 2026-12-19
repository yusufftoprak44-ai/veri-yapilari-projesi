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
import java.util.Collections;
import java.util.List;

public class AnaEkran {
    private static final Path VERI_DOSYASI = Paths.get("veriler.lab");
    private static final int MAX_SAAT = 4;

    private final LabYonetim yonetim = new LabYonetim();
    private TableView<Ekipman> ekipmanTablosu;
    private TableView<Rezervasyon> rezTablosu;
    private ComboBox<String> cmbEkipman;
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
                durumNormale("Veriler dosyadan yenilendi.");
            } catch (IOException ex) {
                uyari("Yükleme hatası: " + ex.getMessage());
            }
        });
        btnKaydet.setOnAction(e -> __MANUEL_KAYDET__());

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

        Scene scene = new Scene(kok, 1020, 680);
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
        TableColumn<Ekipman, String> cSaat = new TableColumn<>("Çalışma Saatleri");
        cSaat.setCellValueFactory(d -> new SimpleStringProperty("09:00 - 17:00"));
        ekipmanTablosu.getColumns().addAll(cKod, cAd, cKat, cSaat);
        ekipmanTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(ekipmanTablosu, Priority.ALWAYS);

        TextField txtKod = new TextField();
        txtKod.setPromptText("Örn: OSL-01");
        TextField txtAd = new TextField();
        txtAd.setPromptText("Ekipman adı");
        TextField txtKat = new TextField();
        txtKat.setPromptText("Örn: Elektronik");

        Button btnEkle = new Button("Ekle");
        btnEkle.getStyleClass().add("btn-yesil");
        Button btnGuncelle = new Button("Güncelle");
        Button btnSil = new Button("Sil");
        btnSil.getStyleClass().add("btn-tehlike");

        btnEkle.setOnAction(e -> {
            String hata = yonetim.ekipmanEkle(txtKod.getText(), txtAd.getText(), txtKat.getText(), null);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                txtKod.clear();
                txtAd.clear();
                txtKat.clear();
            }
        });

        btnGuncelle.setOnAction(e -> {
            String hata = yonetim.ekipmanGuncelle(txtKod.getText(), txtAd.getText(), txtKat.getText(), null);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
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
                degisiklikYapildi();
            }
        });

        ekipmanTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                txtKod.setText(yeni.getEkipmanKodu());
                txtAd.setText(yeni.getEkipmanAdi());
                txtKat.setText(yeni.getKategori());
            }
        });

        HBox form = new HBox(10,
                new Label("Kod:"), txtKod,
                new Label("Ad:"), txtAd,
                new Label("Kategori:"), txtKat
        );
        form.setAlignment(Pos.CENTER_LEFT);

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

        cmbEkipman = new ComboBox<>();
        cmbEkipman.setPromptText("Ekipman seçin");
        cmbEkipman.setPrefWidth(160);

        DatePicker dpTarih = new DatePicker(LocalDate.now());

        List<ToggleButton> saatButonlari = new ArrayList<>();
        HBox saatKutusu = new HBox(8);
        saatKutusu.setAlignment(Pos.CENTER_LEFT);
        for (int saat = 9; saat < 17; saat++) {
            String etiket = String.format("%02d:00-%02d:00", saat, saat + 1);
            ToggleButton btn = new ToggleButton(etiket);
            btn.getStyleClass().add("saat-btn");
            btn.setUserData(saat);
            btn.setOnAction(e -> {
                long seciliSayisi = saatButonlari.stream().filter(ToggleButton::isSelected).count();
                if (seciliSayisi > MAX_SAAT) {
                    btn.setSelected(false);
                    uyari("Tek seferde en fazla " + MAX_SAAT + " saat seçebilirsiniz.");
                }
            });
            saatButonlari.add(btn);
            saatKutusu.getChildren().add(btn);
        }

        Runnable butonlariYenile = () -> {
            String kod = cmbEkipman.getValue();
            LocalDate gun = dpTarih.getValue();
            Rezervasyon seciliRez = rezTablosu.getSelectionModel().getSelectedItem();
            String haricId = (seciliRez != null) ? seciliRez.getRezervasyonId() : null;
            for (ToggleButton btn : saatButonlari) {
                int s = (int) btn.getUserData();
                boolean dolu = (kod != null && gun != null)
                        && yonetim.cakismaVarMi(kod, gun, LocalTime.of(s, 0), LocalTime.of(s + 1, 0), haricId);
                btn.setDisable(dolu);
                if (dolu) {
                    btn.setSelected(false);
                }
            }
        };

        cmbEkipman.setOnAction(e -> butonlariYenile.run());
        dpTarih.setOnAction(e -> butonlariYenile.run());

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
            LocalTime[] aralik = seciliAralik(saatButonlari);
            if (aralik == null) {
                return;
            }
            String hata = yonetim.rezervasyonEkle(txtOgr.getText(), cmbEkipman.getValue(), dpTarih.getValue(), aralik[0], aralik[1]);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                butonlariYenile.run();
                saatButonlari.forEach(b -> b.setSelected(false));
            }
        });

        btnGuncelle.setOnAction(e -> {
            Rezervasyon secili = rezTablosu.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyari("Önce tablodan bir rezervasyon seçin.");
                return;
            }
            LocalTime[] aralik = seciliAralik(saatButonlari);
            if (aralik == null) {
                return;
            }
            String hata = yonetim.rezervasyonGuncelle(
                    secili.getRezervasyonId(), txtOgr.getText(), cmbEkipman.getValue(), dpTarih.getValue(), aralik[0], aralik[1]);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                butonlariYenile.run();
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
                degisiklikYapildi();
                butonlariYenile.run();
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
                cmbEkipman.setValue(yeni.getEkipmanKodu());
                dpTarih.setValue(yeni.getTarih());
                butonlariYenile.run();
                for (ToggleButton btn : saatButonlari) {
                    int s = (int) btn.getUserData();
                    boolean icinde = !LocalTime.of(s, 0).isBefore(yeni.getBaslangic())
                            && LocalTime.of(s + 1, 0).compareTo(yeni.getBitis()) <= 0;
                    btn.setSelected(icinde);
                }
            }
        });

        HBox ustForm = new HBox(10,
                new Label("Öğrenci No:"), txtOgr,
                new Label("Ekipman:"), cmbEkipman,
                new Label("Tarih:"), dpTarih
        );
        ustForm.setAlignment(Pos.CENTER_LEFT);

        Label saatBaslik = new Label("Saat Seçimi (en fazla " + MAX_SAAT + " ardışık saat, kırmızı = dolu):");

        Region araBosluk = new Region();
        HBox.setHgrow(araBosluk, Priority.ALWAYS);
        HBox butonlar = new HBox(8, btnEkle, btnGuncelle, btnSil, araBosluk, btnTarihSirala, btnAdSirala);

        VBox kart = new VBox(12, ustForm, saatBaslik, saatKutusu, butonlar);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, rezTablosu);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private LocalTime[] seciliAralik(List<ToggleButton> saatButonlari) {
        List<Integer> secilenler = new ArrayList<>();
        for (ToggleButton btn : saatButonlari) {
            if (btn.isSelected()) {
                secilenler.add((int) btn.getUserData());
            }
        }
        if (secilenler.isEmpty()) {
            uyari("En az 1 saat dilimi seçmelisiniz.");
            return null;
        }
        Collections.sort(secilenler);
        for (int i = 1; i < secilenler.size(); i++) {
            if (secilenler.get(i) != secilenler.get(i - 1) + 1) {
                uyari("Lütfen ardışık saat dilimleri seçin.");
                return null;
            }
        }
        return new LocalTime[]{
                LocalTime.of(secilenler.get(0), 0),
                LocalTime.of(secilenler.get(secilenler.size() - 1) + 1, 0)
        };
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

    private void tablolariYenile() {
        List<Ekipman> eListe = yonetim.getEkipmanlar().listeyeCevir();
        ekipmanTablosu.setItems(FXCollections.observableArrayList(eListe));
        rezTablosu.setItems(FXCollections.observableArrayList(yonetim.getRezervasyonlar().listeyeCevir()));

        if (cmbEkipman != null) {
            String secili = cmbEkipman.getValue();
            List<String> kodlar = new ArrayList<>();
            for (Ekipman e : eListe) {
                kodlar.add(e.getEkipmanKodu());
            }
            cmbEkipman.setItems(FXCollections.observableArrayList(kodlar));
            if (secili != null && kodlar.contains(secili)) {
                cmbEkipman.setValue(secili);
            }
        }
    }

    private void degisiklikYapildi() {
        durumLabel.getStyleClass().remove("durum-yazi");
        if (!durumLabel.getStyleClass().contains("durum-uyari")) {
            durumLabel.getStyleClass().add("durum-uyari");
        }
        durumLabel.setText("Değişiklikler kaydedilmedi!");
    }

    private void durumNormale(String mesaj) {
        durumLabel.getStyleClass().remove("durum-uyari");
        if (!durumLabel.getStyleClass().contains("durum-yazi")) {
            durumLabel.getStyleClass().add("durum-yazi");
        }
        durumLabel.setText(mesaj);
    }

    private void kaydet() {
        try {
            DosyaYoneticisi.dosyayaKaydet(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
            durumNormale("Değişiklikler kaydedildi.");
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
