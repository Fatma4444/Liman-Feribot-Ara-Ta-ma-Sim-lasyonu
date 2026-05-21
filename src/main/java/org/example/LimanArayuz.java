package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;
import java.util.*;

public class LimanArayuz extends Application {

    private TextArea log = new TextArea();
    private HashTable ht = new HashTable();
    private List<Arac> tumAraclar = new ArrayList<>();

    @Override
    public void start(Stage stage) {

        Canvas seaCanvas = new Canvas(1100, 820);

        AnimationTimer seaAnimation = new AnimationTimer() {
            double t = 0;

            @Override
            public void handle(long now) {
                t += 0.035;
                drawSea(seaCanvas, t);
            }
        };
        seaAnimation.start();

        log.setEditable(false);
        log.setStyle("""
            -fx-font-family: 'Consolas';
            -fx-font-size: 13px;
            -fx-control-inner-background: rgba(2,6,23,0.72);
            -fx-text-fill: #e0f2fe;
            -fx-border-color: #0284c7;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
        """);

        Label title = new Label("YENİ ARAÇ KAYDI");
        title.setStyle("""
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
        """);

        Label lblPlaka = new Label("Plaka");
        Label lblSaat = new Label("Gişe Saati");
        Label lblTip = new Label("Araç Tipi");

        lblPlaka.setStyle("-fx-text-fill: white;");
        lblSaat.setStyle("-fx-text-fill: white;");
        lblTip.setStyle("-fx-text-fill: white;");

        TextField tfPlaka = new TextField();
        tfPlaka.setPromptText("Örn: 34ABC123");

        TextField tfSaat = new TextField();
        tfSaat.setPromptText("Örn: 11.45");

        ComboBox<String> cbTip = new ComboBox<>();
        cbTip.getItems().addAll("1 - Ağır Vasıta", "2 - Otomobil");
        cbTip.getSelectionModel().selectFirst();

        Button btnEkle = new Button("ARAÇ KAYDET");
        btnEkle.setPrefHeight(42);
        btnEkle.setStyle("""
            -fx-background-color: linear-gradient(to right, #0284c7, #1d4ed8);
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);

        btnEkle.setOnAction(e -> {
            String plaka = tfPlaka.getText().trim().toUpperCase();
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

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(10);

        form.add(lblPlaka, 0, 0);
        form.add(lblSaat, 1, 0);
        form.add(lblTip, 2, 0);

        form.add(tfPlaka, 0, 1);
        form.add(tfSaat, 1, 1);
        form.add(cbTip, 2, 1);
        form.add(btnEkle, 3, 1);

        VBox vehiclePanel = new VBox(14, title, form);
        vehiclePanel.setPadding(new Insets(20));
        vehiclePanel.setMaxWidth(720);
        vehiclePanel.setStyle("""
            -fx-background-color: rgba(2,6,23,0.82);
            -fx-background-radius: 14;
            -fx-border-color: #0284c7;
            -fx-border-radius: 14;
        """);

        Button btnSimule = new Button("▶  SİMÜLASYONU BAŞLAT");
        btnSimule.setPrefSize(360, 55);
        btnSimule.setStyle("""
            -fx-background-color: linear-gradient(to right, #15803d, #16a34a);
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-background-radius: 12;
            -fx-cursor: hand;
        """);
        btnSimule.setOnAction(e -> calistir());

        Label raporTitle = new Label("OPERASYON SONUÇ RAPORU");
        raporTitle.setStyle("""
            -fx-text-fill: white;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
        """);

        VBox raporPanel = new VBox(10, raporTitle, log);
        raporPanel.setPadding(new Insets(16));
        raporPanel.setStyle("""
            -fx-background-color: rgba(2,6,23,0.65);
            -fx-background-radius: 14;
            -fx-border-color: #0284c7;
            -fx-border-radius: 14;
        """);

        VBox.setVgrow(log, Priority.ALWAYS);
        VBox.setVgrow(raporPanel, Priority.ALWAYS);

        VBox ui = new VBox(18, vehiclePanel, btnSimule, raporPanel);
        ui.setPadding(new Insets(22));

        StackPane root = new StackPane(seaCanvas, ui);

        seaCanvas.widthProperty().bind(root.widthProperty());
        seaCanvas.heightProperty().bind(root.heightProperty());

        stage.setScene(new Scene(root, 1100, 820));
        stage.setTitle("Liman Feribot Simülasyonu");
        stage.show();
    }

    private void drawSea(Canvas canvas, double t) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double w = canvas.getWidth();
        double h = canvas.getHeight();

        gc.setFill(Color.rgb(3, 7, 18));
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.rgb(8, 22, 42));
        gc.fillRect(0, 0, w, h);

        gc.setStroke(Color.rgb(80, 180, 255, 0.22));
        gc.setLineWidth(2);

        for (int y = 240; y < h; y += 28) {
            gc.beginPath();

            for (int x = 0; x <= w; x += 12) {
                double wave =
                        Math.sin((x * 0.025) + t + y * 0.03) * 14
                                + Math.sin((x * 0.045) - t * 1.7) * 7;

                double yy = y + wave;

                if (x == 0) {
                    gc.moveTo(x, yy);
                } else {
                    gc.lineTo(x, yy);
                }
            }

            gc.stroke();
        }

        gc.setStroke(Color.rgb(180, 230, 255, 0.35));
        gc.setLineWidth(1.2);

        for (int i = 0; i < 18; i++) {
            double x = (i * 90 + t * 70) % (w + 120) - 120;
            double y = 350 + Math.sin(t + i) * 80 + i * 18;
            gc.strokeLine(x, y, x + 70, y + 8);
        }

        gc.setFill(Color.rgb(255, 255, 255, 0.08));

        for (int i = 0; i < 40; i++) {
            double x = (i * 53 + t * 120) % w;
            double y = 330 + ((i * 37) % 420);
            gc.fillOval(x, y, 3, 3);
        }

        gc.setStroke(Color.rgb(180, 220, 255, 0.25));
        gc.setLineWidth(1);

        for (int i = 0; i < 20; i++) {
            double x = (i * 80 + t * 90) % w;
            gc.strokeLine(x, 0, x - 30, h);
        }

        double shipY = 230 + Math.sin(t) * 8;

        gc.setFill(Color.rgb(240, 248, 255, 0.96));
        gc.fillRect(w - 330, shipY, 230, 45);

        gc.setFill(Color.rgb(255, 255, 255, 0.98));
        gc.fillRect(w - 285, shipY - 45, 130, 48);

        gc.setFill(Color.rgb(220, 230, 240, 0.98));
        gc.fillPolygon(
                new double[]{w - 350, w - 75, w - 115, w - 315},
                new double[]{shipY + 45, shipY + 45, shipY + 85, shipY + 85},
                4
        );

        gc.setStroke(Color.rgb(255, 255, 255, 0.95));
        gc.setLineWidth(2);
        gc.strokeLine(w - 220, shipY - 45, w - 220, shipY - 110);

        gc.setFill(Color.rgb(255, 255, 200, 0.95));

        for (int i = 0; i < 5; i++) {
            gc.fillOval(w - 270 + i * 24, shipY - 25, 8, 8);
        }

        gc.setStroke(Color.rgb(255, 255, 255, 0.55));
        gc.setLineWidth(1.5);
        gc.strokeLine(w - 250, shipY - 110, w - 180, shipY - 60);
    }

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

    private void calistir() {
        try {
            log.clear();
            tumAraclar.clear();
            ht = new HashTable();

            Queue<Feribot> feribotKuyrugu = new Queue<>();

            Scanner sA = new Scanner(new File("Arac.txt"));

            while (sA.hasNextLine()) {
                String line = sA.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("-");
                if (p.length < 5) continue;

                String plaka = p[2];
                double giseSaati = Double.parseDouble(p[3]);
                int tip = Integer.parseInt(p[4]);

                if (!ht.plakaVarMi(plaka)) {
                    ht.ekle(plaka);
                    tumAraclar.add(new Arac(plaka, giseSaati, tip));
                }
            }

            tumAraclar.sort(Comparator.comparingDouble(a -> a.giseSaati));

            for (int i = 0; i < tumAraclar.size(); i++) {
                tumAraclar.get(i).aracNo = i + 1;
            }

            Scanner sF = new Scanner(new File("Feribot.txt"));

            while (sF.hasNextLine()) {
                String line = sF.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("-");
                if (p.length < 4) continue;

                Feribot f = new Feribot(
                        p[0],
                        Integer.parseInt(p[1]),
                        Double.parseDouble(p[2]),
                        Double.parseDouble(p[3])
                );

                feribotKuyrugu.enqueue(f);
            }

            double suankiZaman = 0;
            int aracIdx = 0;

            Queue<Arac> bekleyen1 = new Queue<>();
            Queue<Arac> bekleyen2 = new Queue<>();

            goster("========== SİMÜLASYON BAŞLADI ==========\n\n");

            while (!feribotKuyrugu.isEmpty()) {
                Feribot f = feribotKuyrugu.dequeue();

                suankiZaman = Math.max(suankiZaman, f.rGirisSaati);

                double sonBinenGiseSaati = 0;
                boolean gemiRihtimda = true;

                while (gemiRihtimda) {

                    while (aracIdx < tumAraclar.size()
                            && tumAraclar.get(aracIdx).giseSaati <= suankiZaman) {

                        Arac a = tumAraclar.get(aracIdx++);

                        if (a.aracNo % 2 != 0) {
                            bekleyen1.enqueue(a);
                        } else {
                            bekleyen2.enqueue(a);
                        }
                    }

                    boolean yuklemeOldu = false;

                    if (!bekleyen1.isEmpty() && yukleDene(f, bekleyen1.peek())) {
                        Arac yuklenen = bekleyen1.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = yuklenen.giseSaati;
                        yuklemeOldu = true;
                    }

                    if (!bekleyen2.isEmpty() && yukleDene(f, bekleyen2.peek())) {
                        Arac yuklenen = bekleyen2.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = Math.max(sonBinenGiseSaati, yuklenen.giseSaati);
                        yuklemeOldu = true;
                    }

                    boolean erkenKalkis = (f.alt.size() == 5 && f.ust.size() == 5);
                    boolean saatGeldi = (suankiZaman >= f.rKalkis);
                    boolean kural1 = saatGeldi && (f.alt.size() >= 3 && f.ust.size() >= 3);
                    boolean kural2 = saatGeldi && (f.alt.size() == 5 || f.ust.size() == 5);

                    if (erkenKalkis || kural1 || kural2) {

                        if (erkenKalkis) {
                            f.gercekKalkis = sonBinenGiseSaati;
                        } else {
                            f.gercekKalkis = Math.max(sonBinenGiseSaati, f.rKalkis);
                        }

                        raporla(f);
                        suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                        gemiRihtimda = false;

                    } else if (!yuklemeOldu) {

                        if (aracIdx < tumAraclar.size()) {
                            double sonrakiAracSaati = tumAraclar.get(aracIdx).giseSaati;

                            if (suankiZaman < f.rKalkis) {
                                suankiZaman = Math.min(sonrakiAracSaati, f.rKalkis);
                            } else {
                                suankiZaman = sonrakiAracSaati;
                            }

                        } else {

                            if (suankiZaman < f.rKalkis) {
                                suankiZaman = f.rKalkis;
                            } else {
                                f.gercekKalkis = sonBinenGiseSaati;
                                raporla(f);
                                suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                                gemiRihtimda = false;
                            }
                        }
                    }
                }
            }

        } catch (Exception ex) {
            goster("Hata: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    private boolean yukleDene(Feribot f, Arac a) {

        if (a.tip == 1 && f.alt.size() < 5) {
            f.alt.push(a);
            return true;
        }

        if (a.tip == 2 && f.ust.size() < 5) {
            f.ust.push(a);
            return true;
        }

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
            for (int i = 0; i < altListe.size(); i++) {
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), altListe.get(i).plaka));
            }
            goster("....\n\n");
        }

        goster("Üst Kat Araç Bilgileri\n");

        List<Arac> ustListe = stackToList(f.ust);

        if (ustListe.isEmpty()) {
            goster("....\n\n");
        } else {
            for (int i = 0; i < ustListe.size(); i++) {
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), ustListe.get(i).plaka));
            }
            goster("....\n\n");
        }

        goster("--------------------------------------------------\n\n");
    }

    private List<Arac> stackToList(Stack<Arac> s) {

        List<Arac> list = new ArrayList<>();
        Stack<Arac> gecici = new Stack<>(100);

        while (!s.isEmpty()) {
            Arac a = s.pop();
            list.add(a);
            gecici.push(a);
        }

        while (!gecici.isEmpty()) {
            s.push(gecici.pop());
        }

        Collections.reverse(list);
        return list;
    }

    private void goster(String mesaj) {
        log.appendText(mesaj);
    }

    public static void main(String[] args) {
        launch(args);
    }
}