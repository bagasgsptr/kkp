/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package inventori_barang;

import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import net.proteanit.sql.DbUtils;
/**
 *
 * @author muhamadyusuf
 */
public final class Frmmain extends javax.swing.JFrame {

    /**
     * Creates new form Frmmain
     */
    inventori_barang.koneksi konek = new inventori_barang.koneksi();
    inventori_barang.PetugasSession PetugasSession = new inventori_barang.PetugasSession();

    // Barang dengan stok 1 s/d BATAS_STOK_MENIPIS dianggap menipis (stok 0 = habis).
    // Angka yang sama dipakai di laporan "Stok Menipis" (report_stokMenipis.jrxml).
    public static final int BATAS_STOK_MENIPIS = 10;

    private final javax.swing.JLabel lblclock = new javax.swing.JLabel();
    private final java.text.SimpleDateFormat clockFormat =
            new java.text.SimpleDateFormat("EEEE, dd MMMM yyyy  HH:mm:ss", new java.util.Locale("id", "ID"));
    private javax.swing.Timer clockTimer;
    private inventori_barang.ui.StatCard cardTotal, cardAman, cardMenipis, cardHabis;
    private javax.swing.JComboBox<String> cmbFilterHistori;
    
    public Frmmain(){
        ImageIcon img = new ImageIcon("src/inventori_barang/img/icon.png");
        this.setIconImage(img.getImage());
        initComponents();
        buildDashboard();
        pack();
        initUI();
        lblnama.setText(PetugasSession.getU_nama());
        startClock();
        
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                GetData();
            }
        });
    }
    
    public void windowActivated(WindowEvent e) {
        System.out.println("Window Activated Event");
    }

    public void windowDeactivated(WindowEvent e) {
        System.out.println("Window Deactivated Event");
    }

    private void initUI(){
        Dimension windowSize = getSize();
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Point centerPoint = ge.getCenterPoint();
        
        int dx = centerPoint.x - windowSize.width / 2;
        int dy = centerPoint.y - windowSize.height / 2;    
        setLocation(dx, dy);
        
    }
    
    public void focusGained(FocusEvent fe){
        System.out.println("Focus gained in JPanel");
    }

    public void focusLost(FocusEvent fe){
        System.out.println("Focus lost in JPanel");
    }

    private void GetData(){
        try {
            Connection conn = konek.openkoneksi();
            java.sql.Statement stm = conn.createStatement();
            java.sql.ResultSet sql = stm.executeQuery(queryHistori());
            datatable.setModel(DbUtils.resultSetToTableModel(sql));
            int[] lebar = {88, 68, 62, 200, 62, 140, 130};
            for (int i = 0; i < lebar.length && i < datatable.getColumnCount(); i++) {
                datatable.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            }

            // ringkasan stok untuk kartu pemberitahuan
            java.sql.ResultSet rc = stm.executeQuery("SELECT COUNT(*) AS total, "
                    + "COALESCE(SUM(stok > " + BATAS_STOK_MENIPIS + "), 0) AS aman, "
                    + "COALESCE(SUM(stok > 0 AND stok <= " + BATAS_STOK_MENIPIS + "), 0) AS menipis, "
                    + "COALESCE(SUM(stok <= 0), 0) AS habis FROM tmbarang");
            if (rc.next()) {
                cardTotal.setValue(rc.getInt("total"));
                cardAman.setValue(rc.getInt("aman"));
                cardMenipis.setValue(rc.getInt("menipis"));
                cardHabis.setValue(rc.getInt("habis"));
            }
            konek.closekoneksi();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error " + e);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Frmbarang.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void GetData_View(){
        
    }

    /**
     * Menyusun ulang tampilan dashboard lewat kode: tombol, judul, user session
     * + jam realtime, 4 kartu stok, dan histori barang masuk/keluar. Dibuat di sini (bukan di
     * Form Editor) supaya tidak tertimpa saat form di-generate ulang.
     */
    private void buildDashboard(){
        java.awt.Font fontBold = new java.awt.Font("Microsoft Sans Serif", 1, 14);
        lblnama.setFont(fontBold);
        lblclock.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 14));
        lblnama.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblclock.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        // tombol menu atas
        int lebarTombol = Math.max(jButton1.getPreferredSize().width,
                Math.max(jButton2.getPreferredSize().width, jButton3.getPreferredSize().width)) + 8;
        jButton1.setPreferredSize(new Dimension(lebarTombol, 62));
        jButton2.setPreferredSize(new Dimension(lebarTombol, 62));
        jButton3.setPreferredSize(new Dimension(lebarTombol, 62));
        jButton4.setPreferredSize(new Dimension(62, 62));
        javax.swing.JPanel panelTombol = new javax.swing.JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelTombol.setOpaque(false);
        panelTombol.add(jButton1);
        panelTombol.add(jButton2);
        panelTombol.add(jButton3);
        panelTombol.add(jButton4);

        // judul di kiri, user session + jam di kanan
        javax.swing.JPanel panelInfo = new javax.swing.JPanel(new GridLayout(2, 1, 0, 4));
        panelInfo.setOpaque(false);
        panelInfo.add(lblnama);
        panelInfo.add(lblclock);
        javax.swing.JPanel panelJudul = new javax.swing.JPanel(new BorderLayout());
        panelJudul.setOpaque(false);
        panelJudul.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 4, 0, 6));
        panelJudul.add(jLabel1, BorderLayout.WEST);
        panelJudul.add(panelInfo, BorderLayout.EAST);

        javax.swing.JPanel panelAtas = new javax.swing.JPanel(new BorderLayout(0, 14));
        panelAtas.setOpaque(false);
        panelAtas.add(panelTombol, BorderLayout.NORTH);
        panelAtas.add(panelJudul, BorderLayout.CENTER);

        // 4 kartu pemberitahuan stok
        cardTotal = new inventori_barang.ui.StatCard("Total Barang", "item terdaftar", new Color(43, 152, 240));
        cardAman = new inventori_barang.ui.StatCard("Stok Aman", "stok di atas " + BATAS_STOK_MENIPIS, new Color(39, 174, 96));
        cardMenipis = new inventori_barang.ui.StatCard("Stok Menipis", "stok 1 - " + BATAS_STOK_MENIPIS, new Color(243, 156, 18));
        cardHabis = new inventori_barang.ui.StatCard("Stok Habis", "perlu segera restok", new Color(231, 76, 60));
        javax.swing.JPanel panelKartu = new javax.swing.JPanel(new GridLayout(1, 4, 12, 0));
        panelKartu.setOpaque(false);
        panelKartu.add(cardTotal);
        panelKartu.add(cardAman);
        panelKartu.add(cardMenipis);
        panelKartu.add(cardHabis);

        // gambar + tabel barang
        jLabel2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jScrollPane1.setPreferredSize(new Dimension(780, 330));
        jScrollPane1.getViewport().setBackground(Color.WHITE);
        datatable.setBackground(Color.WHITE);
        datatable.setFillsViewportHeight(true);
        datatable.setRowHeight(24);
        datatable.setShowGrid(true);
        datatable.setGridColor(new Color(225, 230, 236));
        datatable.getTableHeader().setFont(new java.awt.Font("Microsoft Sans Serif", 1, 13));
        ((javax.swing.table.DefaultTableCellRenderer) datatable.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        javax.swing.JLabel lblHistori = new javax.swing.JLabel("Histori Barang Masuk & Barang Keluar");
        lblHistori.setFont(fontBold);
        cmbFilterHistori = new javax.swing.JComboBox<String>(new String[] { "Semua", "Barang Masuk", "Barang Keluar" });
        cmbFilterHistori.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                GetData();
            }
        });
        javax.swing.JPanel panelHeaderTabel = new javax.swing.JPanel(new BorderLayout());
        panelHeaderTabel.setOpaque(false);
        panelHeaderTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 6, 0));
        panelHeaderTabel.add(lblHistori, BorderLayout.WEST);
        panelHeaderTabel.add(cmbFilterHistori, BorderLayout.EAST);
        javax.swing.JPanel panelHistori = new javax.swing.JPanel(new BorderLayout());
        panelHistori.setOpaque(false);
        panelHistori.add(panelHeaderTabel, BorderLayout.NORTH);
        panelHistori.add(jScrollPane1, BorderLayout.CENTER);
        javax.swing.JPanel panelTabel = new javax.swing.JPanel(new BorderLayout(35, 0));
        panelTabel.setOpaque(false);
        panelTabel.add(jLabel2, BorderLayout.WEST);
        panelTabel.add(panelHistori, BorderLayout.CENTER);

        javax.swing.JPanel panelTengah = new javax.swing.JPanel(new BorderLayout(0, 12));
        panelTengah.setOpaque(false);
        panelTengah.add(panelKartu, BorderLayout.NORTH);
        panelTengah.add(panelTabel, BorderLayout.CENTER);

        dialogBackground1.removeAll();
        dialogBackground1.setLayout(new BorderLayout(0, 12));
        dialogBackground1.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 24, 24, 24));
        dialogBackground1.add(panelAtas, BorderLayout.NORTH);
        dialogBackground1.add(panelTengah, BorderLayout.CENTER);

        // baris selang-seling; kolom Jenis diberi warna (Masuk = hijau, Keluar = oranye)
        datatable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                javax.swing.JLabel c = (javax.swing.JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                String kolom = table.getColumnName(column);
                boolean tengah = kolom.equals("Tanggal") || kolom.equals("Jenis") || kolom.equals("Jumlah");
                c.setHorizontalAlignment(tengah ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT);
                c.setFont(table.getFont());
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(244, 248, 252));
                    c.setForeground(Color.BLACK);
                    if (kolom.equals("Jenis")) {
                        c.setFont(table.getFont().deriveFont(java.awt.Font.BOLD));
                        c.setForeground("Masuk".equals(String.valueOf(value)) ? new Color(39, 174, 96) : new Color(211, 84, 0));
                    }
                }
                return c;
            }
        });
    }

    // Histori transaksi barang masuk dan barang keluar (terbaru di atas, maksimal 200 baris)
    private String queryHistori(){
        String filter = (cmbFilterHistori == null) ? "Semua" : String.valueOf(cmbFilterHistori.getSelectedItem());
        String masuk = "SELECT trbarang_masuk.tgl AS urut, trbarang_masuk.id AS ref, 'Masuk' AS jenis, "
                + "CONVERT(tmbarang.kode USING utf8mb4) AS kode, CONVERT(tmbarang.nama USING utf8mb4) AS nama, "
                + "d.jumlah AS jumlah, CONVERT(COALESCE(tmsupplier.nama, '-') USING utf8mb4) AS pihak, "
                + "CONVERT(COALESCE(tmpetugas.nama, '-') USING utf8mb4) AS petugas "
                + "FROM trbarang_masuk "
                + "JOIN trbarang_masuk_detail d ON d.id_barang_masuk = trbarang_masuk.id "
                + "JOIN tmbarang ON tmbarang.id = d.id_barang "
                + "LEFT JOIN tmsupplier ON tmsupplier.id = trbarang_masuk.id_supplier "
                + "LEFT JOIN tmpetugas ON tmpetugas.id = trbarang_masuk.id_petugas";
        String keluar = "SELECT trbarang_keluar.tgl AS urut, trbarang_keluar.id AS ref, 'Keluar' AS jenis, "
                + "CONVERT(tmbarang.kode USING utf8mb4) AS kode, CONVERT(tmbarang.nama USING utf8mb4) AS nama, "
                + "d.jumlah AS jumlah, CONVERT(COALESCE(tmdistribusi.nama, '-') USING utf8mb4) AS pihak, "
                + "CONVERT(COALESCE(tmpetugas.nama, '-') USING utf8mb4) AS petugas "
                + "FROM trbarang_keluar "
                + "JOIN trbarang_keluar_detail d ON d.id_barang_keluar = trbarang_keluar.id "
                + "JOIN tmbarang ON tmbarang.id = d.id_barang "
                + "LEFT JOIN tmdistribusi ON tmdistribusi.id = trbarang_keluar.id_distribusi "
                + "LEFT JOIN tmpetugas ON tmpetugas.id = trbarang_keluar.id_petugas";
        String sumber;
        if ("Barang Masuk".equals(filter)) {
            sumber = masuk;
        } else if ("Barang Keluar".equals(filter)) {
            sumber = keluar;
        } else {
            sumber = masuk + " UNION ALL " + keluar;
        }
        return "SELECT DATE_FORMAT(urut, '%d-%m-%Y') AS `Tanggal`, jenis AS `Jenis`, kode AS `Kode`, "
                + "nama AS `Nama Barang`, jumlah AS `Jumlah`, pihak AS `Supplier / Tujuan`, petugas AS `Petugas` "
                + "FROM (" + sumber + ") histori ORDER BY urut DESC, ref DESC, jenis LIMIT 200";
    }

    private void startClock(){
        updateClock();
        clockTimer = new javax.swing.Timer(1000, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateClock();
            }
        });
        clockTimer.start();
    }

    private void updateClock(){
        lblclock.setText(clockFormat.format(new java.util.Date()));
    }

    @Override
    public void dispose(){
        if (clockTimer != null) {
            clockTimer.stop();
        }
        super.dispose();
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        dialogBackground1 = new inventori_barang.ui.DialogBackground();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        lblnama = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        datatable = new javax.swing.JTable(){
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenu5 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Inventori Barang");

        jButton1.setFont(new java.awt.Font("Microsoft Sans Serif", 1, 14)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/inventori_barang/img/in.png"))); // NOI18N
        jButton1.setText("Barang Masuk");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Microsoft Sans Serif", 1, 14)); // NOI18N
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/inventori_barang/img/out.png"))); // NOI18N
        jButton2.setText("Barang Keluar");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 14)); // NOI18N
        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/inventori_barang/img/print.png"))); // NOI18N
        jButton3.setText("Cetak Laporan");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 14)); // NOI18N
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/inventori_barang/img/lock.png"))); // NOI18N
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Lucida Grande", 0, 24)); // NOI18N
        jLabel1.setText("Dashboard");

        lblnama.setText("Nama");

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/inventori_barang/img/dashboard.png"))); // NOI18N

        datatable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Kode", "Nama", "Kategori", "Satuan", "Stok"
            }
        ));
        datatable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        datatable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                datatableMouseReleased(evt);
            }
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                datatableMouseClicked(evt);
            }
        });
        datatable.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                datatableKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                datatableKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(datatable);

        javax.swing.GroupLayout dialogBackground1Layout = new javax.swing.GroupLayout(dialogBackground1);
        dialogBackground1.setLayout(dialogBackground1Layout);
        dialogBackground1Layout.setHorizontalGroup(
            dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dialogBackground1Layout.createSequentialGroup()
                .addGroup(dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(dialogBackground1Layout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addComponent(jLabel2)
                        .addGap(35, 35, 35)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 510, Short.MAX_VALUE))
                    .addGroup(dialogBackground1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(dialogBackground1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblnama)))
                .addGap(17, 17, 17))
        );
        dialogBackground1Layout.setVerticalGroup(
            dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dialogBackground1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(29, 29, 29)
                .addGroup(dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblnama)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                .addGroup(dialogBackground1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 385, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47))
        );

        jMenuBar1.setBackground(new java.awt.Color(43, 152, 240));
        jMenuBar1.setBorder(null);

        jMenu1.setText("Akun");
        jMenu1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu1MouseClicked(evt);
            }
        });

        jMenuItem6.setText("Profile");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem6);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Master");

        jMenuItem1.setText("Supplier");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem1);

        jMenuItem2.setText("Pegawai");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem2);

        jMenuItem3.setText("Barang");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem3);

        jMenuItem11.setText("Kategori Barang");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem11);

        jMenuItem12.setText("Lokasi Stok (Point Distribusi)");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem12);

        jMenuBar1.add(jMenu2);

        jMenu3.setText("Transaksi");

        jMenuItem4.setText("Barang Masuk");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem4);

        jMenuItem5.setText("Barang Keluar");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem5);

        jMenuBar1.add(jMenu3);

        jMenu4.setText("Cetak Laporan");
        jMenu4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu4MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu4);

        jMenu5.setText("Keluar");
        jMenu5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu5MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu5);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dialogBackground1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dialogBackground1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        // TODO add your handling code here:
        new Frmsupplier(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        // TODO add your handling code here:
        new FrmtransaksiMasuk(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        // TODO add your handling code here:
        new FrmtransaksiKeluar(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:
        new Frmbarang(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        // TODO add your handling code here:
        new FrmbarangKategori(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
        // TODO add your handling code here:
        new Frmdistribusi(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        new Frmpetugas(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenu5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu5MouseClicked
        // TODO add your handling code here:
        new FrmloginPetugas().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu5MouseClicked

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        new FrmloginPetugas().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        new FrmtransaksiMasuk(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        new FrmtransaksiKeluar(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        new Frmlaporan(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jMenu4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu4MouseClicked
        // TODO add your handling code here:
        new Frmlaporan(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenu4MouseClicked

    private void datatableMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_datatableMouseReleased
        // TODO add your handling code here:
        GetData_View();
    }//GEN-LAST:event_datatableMouseReleased

    private void datatableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_datatableMouseClicked
        // TODO add your handling code here:
        GetData_View();
    }//GEN-LAST:event_datatableMouseClicked

    private void datatableKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_datatableKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_datatableKeyPressed

    private void datatableKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_datatableKeyReleased
        // TODO add your handling code here:
        GetData_View();
    }//GEN-LAST:event_datatableKeyReleased

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        // TODO add your handling code here:
        new Frmakun(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Frmmain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Frmmain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Frmmain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Frmmain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Frmmain().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable datatable;
    private inventori_barang.ui.DialogBackground dialogBackground1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem12;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblnama;
    // End of variables declaration//GEN-END:variables
}
