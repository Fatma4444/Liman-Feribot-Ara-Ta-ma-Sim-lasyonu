package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.util.*;

public class LimanArayuz extends Application {

    private TextArea log = new TextArea();
    private HashTable ht = new HashTable();
    private List<Arac> tumAraclar = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        log.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        log.setEditable(false);

        Button btnSimule = new Button("SİMÜLASYONU BAŞLAT");
        btnSimule.setPrefSize(220, 40);
        btnSimule.setOnAction(e -> calistir());

        Label lblPlaka    = new Label("Plaka:");
        TextField tfPlaka = new TextField();
        tfPlaka.setPromptText("Örn: 63HRU99");

        Label lblSaat    = new Label("Gişe Saati:");
        TextField tfSaat = new TextField();
        tfSaat.setPromptText("Örn: 09.30");

        Label lblTip    = new Label("Araç Tipi:");
        ComboBox<String> cbTip = new ComboBox<>();
        cbTip.getItems().addAll("1 - Ağır Vasıta", "2 - Otomobil");
        cbTip.getSelectionModel().selectFirst();

        Button btnEkle = new Button("ARAÇ EKLE");
        btnEkle.setPrefSize(120, 35);
        btnEkle.setOnAction(e -> {
            String plaka   = tfPlaka.getText().trim().toUpperCase();
            String saatStr = tfSaat.getText().trim();
            int tip = cbTip.getSelectionModel().getSelectedIndex() + 1;
            if (plaka.isEmpty() || saatStr.isEmpty()) {
                goster("HATA: Plaka ve saat boş bırakılamaz!\n");
                return;
            }
            try {
                double saat = Double.parseDouble(saatStr);
                aracEkle(plaka, saat, tip);
                tfPlaka.clear();
                tfSaat.clear();
            } catch (NumberFormatException ex) {
                goster("HATA: Geçersiz saat formatı!\n");
            }
        });

        HBox ekleBox = new HBox(10, lblPlaka, tfPlaka, lblSaat, tfSaat, lblTip, cbTip, btnEkle);
        ekleBox.setPadding(new Insets(5));
        ekleBox.setStyle("-fx-border-color: #aaa; -fx-border-radius: 4; -fx-padding: 8;");

        // TextArea kalan tüm alanı kaplar
        VBox.setVgrow(log, Priority.ALWAYS);
        log.setMaxHeight(Double.MAX_VALUE);

        VBox root = new VBox(10, btnSimule, ekleBox, log);
        root.setPadding(new Insets(10));

        stage.setScene(new Scene(root, 1100, 820));
        stage.setTitle("Liman Dinamik Zaman Simülasyonu 2026");
        stage.show();
    }

    // ---------------------------------------------------------------
    //  YENİ ARAÇ EKLEME
    // ---------------------------------------------------------------
    private void aracEkle(String plaka, double saat, int tip) {
        if (ht.plakaVarMi(plaka)) {
            goster(">>> UYARI: " + plaka + " plakalı araç sistemde ZATEN KAYITLI. Tekrar eklenemez.\n");
            return;
        }
        ht.ekle(plaka);
        tumAraclar.add(new Arac(plaka, saat, tip));
        try (FileWriter fw = new FileWriter("Arac.txt", true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.newLine();
            bw.write("*-*-" + plaka + "-" + String.format("%.2f", saat) + "-" + tip);
        } catch (IOException ex) {
            goster("HATA: Arac.txt dosyasına yazılamadı: " + ex.getMessage() + "\n");
            return;
        }
        goster(">>> " + plaka + " plakalı araç sisteme EKLENDİ ve Arac.txt güncellendi.\n");
    }

    // ---------------------------------------------------------------
    //  ANA SİMÜLASYON
    // ---------------------------------------------------------------
    private void calistir() {
        try {
            log.clear();
            tumAraclar.clear();
            ht = new HashTable();

            Queue<Feribot> feribotKuyrugu = new Queue<>();

            // 1. Araçları oku + hash kontrolü
            Scanner sA = new Scanner(new File("Arac.txt"));
            while (sA.hasNextLine()) {
                String line = sA.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("-");
                if (p.length < 5) continue;
                String plaka     = p[2];
                double giseSaati = Double.parseDouble(p[3]);
                int    tip       = Integer.parseInt(p[4]);
                if (!ht.plakaVarMi(plaka)) {
                    ht.ekle(plaka);
                    tumAraclar.add(new Arac(plaka, giseSaati, tip));
                }
            }

            // 2. Gişe saatine göre sırala, araç numarası ata
            tumAraclar.sort(Comparator.comparingDouble(a -> a.giseSaati));
            for (int i = 0; i < tumAraclar.size(); i++) tumAraclar.get(i).aracNo = i + 1;

            // 3. Feribotları oku
            Scanner sF = new Scanner(new File("Feribot.txt"));
            while (sF.hasNextLine()) {
                String line = sF.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("-");
                if (p.length < 4) continue;
                feribotKuyrugu.enqueue(new Feribot(p[0], Integer.parseInt(p[1]),
                        Double.parseDouble(p[2]), Double.parseDouble(p[3])));
            }

            // 4. Ana simülasyon
            double suankiZaman = 0;
            int    aracIdx     = 0;
            Queue<Arac> bekleyen1 = new Queue<>(); // 1. yükleme yolu
            Queue<Arac> bekleyen2 = new Queue<>(); // 2. yükleme yolu
            List<Arac>  atananAraclar = new ArrayList<>();

            goster("========== SİMÜLASYON BAŞLADI ==========\n\n");

            while (!feribotKuyrugu.isEmpty()) {
                Feribot f = feribotKuyrugu.dequeue();

                // Feribot rıhtıma yanaşır
                suankiZaman = Math.max(suankiZaman, f.rGirisSaati);

                double  sonBinenGiseSaati = 0;
                boolean gemiRihtimda      = true;

                while (gemiRihtimda) {

                    // Şu ana kadar gişeden geçmiş araçları yükleme yollarına al
                    while (aracIdx < tumAraclar.size()
                            && tumAraclar.get(aracIdx).giseSaati <= suankiZaman) {
                        Arac a = tumAraclar.get(aracIdx++);
                        if (a.aracNo % 2 != 0) bekleyen1.enqueue(a);
                        else                   bekleyen2.enqueue(a);
                    }

                    // Fermuar yükleme: yol1'den bir araç, sonra yol2'den bir araç
                    boolean yuklemeOldu = false;

                    if (!bekleyen1.isEmpty() && yukleDene(f, bekleyen1.peek())) {
                        Arac yuklenen = bekleyen1.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = yuklenen.giseSaati;
                        atananAraclar.add(yuklenen);
                        yuklemeOldu = true;
                    }
                    if (!bekleyen2.isEmpty() && yukleDene(f, bekleyen2.peek())) {
                        Arac yuklenen = bekleyen2.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = Math.max(sonBinenGiseSaati, yuklenen.giseSaati);
                        atananAraclar.add(yuklenen);
                        yuklemeOldu = true;
                    }

                    // --- KALKIŞ ŞARTI KONTROLÜ ---
                    //
                    // Kural 3 (erken kalkış): her iki kat %100 dolu → saat beklenmez
                    boolean erkenKalkis = (f.alt.size() == 5 && f.ust.size() == 5);
                    //
                    // Kural 1 & 2: SADECE kalkış saati geldiyse kontrol edilir
                    // suankiZaman'ı burada rKalkis ile karşılaştırıyoruz;
                    // yükleme sırasında zaman ilerlemediğinden,
                    // kalkış saatine ulaşmadan bu kurallar devreye girmez.
                    boolean saatGeldi = (suankiZaman >= f.rKalkis);
                    boolean kural1    = saatGeldi && (f.alt.size() >= 3 && f.ust.size() >= 3);
                    boolean kural2    = saatGeldi && (f.alt.size() == 5 || f.ust.size() == 5);

                    if (erkenKalkis || kural1 || kural2) {
                        if (erkenKalkis) {
                            // Her iki kat %100 dolu → erken kalkış
                            // Gerçekleşen kalkış = son binen aracın gişe saati
                            f.gercekKalkis = sonBinenGiseSaati;
                        } else {
                            // Kural 1 veya Kural 2 → kalkış saati beklendi
                            // Tam zamanında: max(sonBinen=09.20, rKalkis=10.00) = 10.00
                            // Gecikmeli    : max(sonBinen=14.15, rKalkis=14.00) = 14.15
                            f.gercekKalkis = Math.max(sonBinenGiseSaati, f.rKalkis);
                        }
                        raporla(f);
                        suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                        gemiRihtimda = false;

                    } else if (!yuklemeOldu) {
                        // Yüklenecek araç yok; ne yapmalı?
                        if (aracIdx < tumAraclar.size()) {
                            // Bir sonraki aracın gişe saatine zaman ilerlet
                            // Ama kalkış saatini geçmemeli — önce kalkış saatini kontrol et
                            double sonrakiAracSaati = tumAraclar.get(aracIdx).giseSaati;
                            if (suankiZaman < f.rKalkis) {
                                // Kalkış saatine veya bir sonraki araca, hangisi önce geliyorsa
                                suankiZaman = Math.min(sonrakiAracSaati, f.rKalkis);
                            } else {
                                suankiZaman = sonrakiAracSaati;
                            }
                        } else {
                            // Hiç araç kalmadı → kalkış saatini bekle (gecikme durumu yok)
                            // Bu durumda bile kalkış şartı sağlanmamışsa feribot boş kalmış demek
                            // Zorunlu kalkış: planlanan kalkış saati
                            if (suankiZaman < f.rKalkis) {
                                suankiZaman = f.rKalkis;
                            } else {
                                // Kalkış saati geçti, araç da yok → çık
                                f.gercekKalkis = sonBinenGiseSaati;
                                raporla(f);
                                suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                                gemiRihtimda = false;
                            }
                        }
                    }
                }
            }

            // 5. Araç bilgileri tablosu (aracNo sıralı)
            goster("\n========== TÜM ARAÇ BİLGİLERİ (Araç No Sıralı) ==========\n");
            goster(String.format("%-12s %-10s %-12s %-10s%n",
                    "Sefer No", "Araç No", "Plaka", "Araç Tipi"));
            goster("----------------------------------------------\n");
            atananAraclar.sort(Comparator.comparingInt(a -> a.aracNo));
            for (Arac a : atananAraclar) {
                goster(String.format("%-12s %-10d %-12s %-10d%n",
                        a.seferNo, a.aracNo, a.plaka, a.tip));
            }
            for (Arac a : tumAraclar) {
                if (a.seferNo.equals("*")) {
                    goster(String.format("%-12s %-10d %-12s %-10d  (Feribota Binemedi)%n",
                            a.seferNo, a.aracNo, a.plaka, a.tip));
                }
            }

        } catch (Exception ex) {
            goster("Hata: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    // ---------------------------------------------------------------
    //  YARDIMCI METODLAR
    // ---------------------------------------------------------------

    private boolean yukleDene(Feribot f, Arac a) {
        if (a.tip == 1 && !f.alt.isFull()) { f.alt.push(a); return true; }
        if (a.tip == 2 && !f.ust.isFull()) { f.ust.push(a); return true; }
        return false;
    }

    private void raporla(Feribot f) {
        double gecikme = Math.max(0, f.gercekKalkis - f.rKalkis);

        goster(String.format("Sefer No = %s%n", f.seferNo));
        goster(String.format("Feribot No = %d%n", f.fNo));
        goster(String.format("Kalkış Saati = %05.2f%n", f.rKalkis));
        goster(String.format("Gerçekleşen Kalkış Saati = %05.2f%n", f.gercekKalkis));
        goster(String.format("Gecikme Süresi = %05.2f%n%n", gecikme));

        goster("Giriş Kat Araç Bilgileri\n");
        List<Arac> altListe = stackToList(f.alt);
        if (altListe.isEmpty()) {
            goster("....\n\n");
        } else {
            for (int i = 0; i < altListe.size(); i++)
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), altListe.get(i).plaka));
            goster("....\n\n");
        }

        goster("Üst Kat Araç Bilgileri\n");
        List<Arac> ustListe = stackToList(f.ust);
        if (ustListe.isEmpty()) {
            goster("....\n\n");
        } else {
            for (int i = 0; i < ustListe.size(); i++)
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), ustListe.get(i).plaka));
            goster("....\n\n");
        }

        goster("--------------------------------------------------\n\n");
    }

    private List<Arac> stackToList(Stack<Arac> s) {
        List<Arac> list = new ArrayList<>();
        while (!s.isEmpty()) list.add(s.pop());
        Collections.reverse(list);
        return list;
    }

    private void goster(String mesaj) {
        log.appendText(mesaj);
    }

    public static void main(String[] args) { launch(args); }
}