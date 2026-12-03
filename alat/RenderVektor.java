import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Pratinjau luring VectorDrawable berjalur M/L/C/H/V/Z, tanpa emulator atau dependensi. */
public final class RenderVektor {
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";
    private static final Pattern TOKEN = Pattern.compile("[MLCHVZmlchvz]|[-+]?(?:[0-9]*\\.)?[0-9]+(?:[eE][-+]?[0-9]+)?");

    public static void main(String[] argumen) throws Exception {
        if (argumen.length == 0 || argumen.length % 3 != 0) {
            throw new IllegalArgumentException("Pakai: RenderVektor sumber.xml hasil.png ukuran [sumber.xml hasil.png ukuran ...]");
        }
        for (int i = 0; i < argumen.length; i += 3) {
            render(Path.of(argumen[i]), Path.of(argumen[i + 1]), Integer.parseInt(argumen[i + 2]));
        }
    }

    private static void render(Path sumber, Path tujuan, int ukuran) throws Exception {
        var pabrik = DocumentBuilderFactory.newInstance();
        pabrik.setNamespaceAware(true);
        pabrik.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        pabrik.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var akar = pabrik.newDocumentBuilder().parse(sumber.toFile()).getDocumentElement();
        var gambar = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        var kanvas = gambar.createGraphics();
        String latar = System.getProperty("pratinjau.latar");
        if (latar != null) {
            kanvas.setColor(new Color(Integer.decode(latar)));
            kanvas.fillRect(0, 0, ukuran, ukuran);
        }
        kanvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        kanvas.scale(ukuran / angka(akar, "viewportWidth", 1), ukuran / angka(akar, "viewportHeight", 1));
        gambarAnak(kanvas, akar);
        kanvas.dispose();
        ImageIO.write(gambar, "png", tujuan.toFile());
        System.out.println("Pratinjau: " + tujuan + " (" + ukuran + " px)");
    }

    private static void gambarAnak(Graphics2D kanvas, Element induk) {
        for (Node simpul = induk.getFirstChild(); simpul != null; simpul = simpul.getNextSibling()) {
            if (!(simpul instanceof Element elemen)) continue;
            if (elemen.getTagName().equals("group")) {
                AffineTransform semula = kanvas.getTransform();
                double px = angka(elemen, "pivotX", 0), py = angka(elemen, "pivotY", 0);
                kanvas.translate(angka(elemen, "translateX", 0) + px, angka(elemen, "translateY", 0) + py);
                kanvas.rotate(Math.toRadians(angka(elemen, "rotation", 0)));
                kanvas.scale(angka(elemen, "scaleX", 1), angka(elemen, "scaleY", 1));
                kanvas.translate(-px, -py);
                gambarAnak(kanvas, elemen);
                kanvas.setTransform(semula);
            } else if (elemen.getTagName().equals("path")) {
                var jalur = jalur(elemen.getAttributeNS(ANDROID, "pathData"));
                Paint isi = warna(elemen.getAttributeNS(ANDROID, "fillColor"));
                var gradasi = elemen.getElementsByTagName("gradient");
                if (gradasi.getLength() > 0) {
                    Element g = (Element) gradasi.item(0);
                    var butir = g.getElementsByTagName("item");
                    float[] posisi = new float[butir.getLength()];
                    Color[] warna = new Color[butir.getLength()];
                    for (int i = 0; i < butir.getLength(); i++) {
                        Element b = (Element) butir.item(i);
                        posisi[i] = (float) angka(b, "offset", 0);
                        warna[i] = warna(b.getAttributeNS(ANDROID, "color"));
                    }
                    isi = new LinearGradientPaint((float) angka(g, "startX", 0),
                        (float) angka(g, "startY", 0), (float) angka(g, "endX", 0),
                        (float) angka(g, "endY", 0), posisi, warna);
                }
                kanvas.setPaint(isi);
                kanvas.fill(jalur);
                String garis = elemen.getAttributeNS(ANDROID, "strokeColor");
                if (!garis.isEmpty()) {
                    kanvas.setColor(warna(garis));
                    kanvas.setStroke(new BasicStroke((float) angka(elemen, "strokeWidth", 1)));
                    kanvas.draw(jalur);
                }
            } else {
                throw new IllegalArgumentException("Elemen belum didukung: " + elemen.getTagName());
            }
        }
    }

    private static double angka(Element e, String nama, double bawaan) {
        String teks = e.getAttributeNS(ANDROID, nama);
        return teks.isEmpty() ? bawaan : Double.parseDouble(teks);
    }

    private static Color warna(String teks) {
        if (teks.isEmpty()) return new Color(0, true);
        long nilai = Long.parseLong(teks.substring(1), 16);
        return new Color((int) (teks.length() == 7 ? nilai | 0xff000000L : nilai), true);
    }

    private static Path2D jalur(String teks) {
        var daftar = new ArrayList<String>();
        var pencocok = TOKEN.matcher(teks);
        while (pencocok.find()) daftar.add(pencocok.group());
        var jalur = new Path2D.Double(Path2D.WIND_EVEN_ODD);
        int i = 0;
        double x = 0, y = 0;
        char perintah = ' ';
        while (i < daftar.size()) {
            String token = daftar.get(i);
            if (Character.isLetter(token.charAt(0))) {
                perintah = token.charAt(0);
                i++;
                if (perintah == 'Z' || perintah == 'z') {
                    jalur.closePath();
                    continue;
                }
            }
            switch (perintah) {
                case 'M', 'L' -> {
                    x = Double.parseDouble(daftar.get(i++));
                    y = Double.parseDouble(daftar.get(i++));
                    if (perintah == 'M') jalur.moveTo(x, y); else jalur.lineTo(x, y);
                }
                case 'C' -> {
                    double x1 = Double.parseDouble(daftar.get(i++));
                    double y1 = Double.parseDouble(daftar.get(i++));
                    double x2 = Double.parseDouble(daftar.get(i++));
                    double y2 = Double.parseDouble(daftar.get(i++));
                    x = Double.parseDouble(daftar.get(i++));
                    y = Double.parseDouble(daftar.get(i++));
                    jalur.curveTo(x1, y1, x2, y2, x, y);
                }
                case 'h' -> { x += Double.parseDouble(daftar.get(i++)); jalur.lineTo(x, y); }
                case 'v' -> { y += Double.parseDouble(daftar.get(i++)); jalur.lineTo(x, y); }
                case 'H' -> { x = Double.parseDouble(daftar.get(i++)); jalur.lineTo(x, y); }
                case 'V' -> { y = Double.parseDouble(daftar.get(i++)); jalur.lineTo(x, y); }
                default -> throw new IllegalArgumentException("Perintah jalur belum didukung: " + perintah);
            }
        }
        return jalur;
    }
}
