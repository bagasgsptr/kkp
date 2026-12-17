package inventori_barang.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Kartu ringkasan (judul, angka besar, keterangan) untuk dashboard.
 */
public class StatCard extends JPanel {
    private final String title;
    private final String note;
    private final Color accent;
    private String value = "0";

    public StatCard(String title, String note, Color accent) {
        this.title = title;
        this.note = note;
        this.accent = accent;
        setOpaque(false);
        setPreferredSize(new Dimension(190, 90));
        setToolTipText(title + " (" + note + ")");
    }

    public void setValue(int v) {
        this.value = String.valueOf(v);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth() - 4;
        int h = getHeight() - 4;
        int arc = 14;

        // bayangan
        g2.setColor(new Color(0, 0, 0, 35));
        g2.fillRoundRect(3, 4, w, h, arc, arc);
        // badan kartu
        g2.setColor(new Color(255, 255, 255, 242));
        g2.fillRoundRect(0, 0, w, h, arc, arc);
        // garis warna di sisi kiri
        Shape oldClip = g2.getClip();
        g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        g2.setColor(accent);
        g2.fillRect(0, 0, 7, h);
        g2.setClip(oldClip);

        g2.setColor(new Color(90, 90, 90));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString(title, 20, 24);

        g2.setColor(accent);
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        g2.drawString(value, 20, 58);

        g2.setColor(new Color(130, 130, 130));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString(note, 20, 76);
        g2.dispose();
    }
}
