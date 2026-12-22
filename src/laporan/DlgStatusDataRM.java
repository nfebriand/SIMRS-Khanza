/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgLhtBiaya.java
 *
 * Created on 12 Jul 10, 16:21:34
 */

package laporan;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import simrskhanza.DlgCariCaraBayar;
import simrskhanza.DlgCariPoli;

/**
 *
 * @author perpustakaan
 */
public final class DlgStatusDataRM extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private final DefaultTableModel tabModeRanapSmc;
    private static final String[] IDENTITAS_RALAN_SMC={"No.Rawat","Tanggal","Dokter Dituju","Nomer RM","Pasien","Poliklinik","Status"};
    private static final int[] LEBAR_IDENTITAS_RALAN_SMC={105,65,150,65,150,130,43};
    private static final String[] KOMPONEN_RALAN_SMC={"SOAPI","Pengkajian Medis","Pengkajian Perawat","Triase IGD","ICD 10","ICD 9","Resume"};
    private static final int[] LEBAR_KOMPONEN_RALAN_SMC={55,100,105,70,54,54,60};
    private static final String[] IDENTITAS_RANAP_SMC={"No.Rawat","Tgl. Masuk","Tgl. Keluar","Dokter Dituju","Nomer RM","Pasien","Bangsal","Status Pulang"};
    private static final int[] LEBAR_IDENTITAS_RANAP_SMC={105,65,65,150,65,150,130,110};
    private static final String[] KOMPONEN_RANAP_SMC={"SOAPI","Pengkajian Medis","Pengkajian Perawat","Triase IGD","ICD 10","ICD 9","Resume","Data Kematian"};
    private static final int[] LEBAR_KOMPONEN_RANAP_SMC={55,100,105,70,54,54,60,90};
    private static final String KOLOM_KELENGKAPAN_SMC="Kelengkapan";
    private static final int LEBAR_KELENGKAPAN_SMC=90;
    private static final String NODE_PENGATURAN_SMC="SIMRSKhanzaSMC/StatusDataRM";
    private boolean[] komponenRalanAktifSmc;
    private boolean[] komponenRanapAktifSmc;
    private static final String[] TABEL_MEDIS_RALAN_SMC={
        "penilaian_medis_ralan","penilaian_medis_igd","penilaian_medis_ralan_anak","penilaian_medis_ralan_bedah_mulut","penilaian_medis_ralan_bedah","penilaian_medis_ralan_gawat_darurat_psikiatri",
        "penilaian_medis_ralan_geriatri","penilaian_medis_ralan_jantung","penilaian_medis_ralan_kandungan","penilaian_medis_ralan_kulitdankelamin","penilaian_medis_ralan_mata","penilaian_medis_ralan_neurologi",
        "penilaian_medis_ralan_orthopedi","penilaian_medis_ralan_paru","penilaian_medis_ralan_penyakit_dalam","penilaian_medis_ralan_psikiatrik","penilaian_medis_ralan_rehab_medik","penilaian_medis_ralan_tht",
        "penilaian_medis_ralan_urologi"
    };
    private static final String[] TABEL_PERAWAT_RALAN_SMC={
        "penilaian_awal_keperawatan_ralan","penilaian_awal_keperawatan_igd","penilaian_awal_keperawatan_gigi","penilaian_awal_keperawatan_kebidanan","penilaian_awal_keperawatan_mata",
        "penilaian_awal_keperawatan_ralan_bayi","penilaian_awal_keperawatan_ralan_geriatri","penilaian_awal_keperawatan_ralan_psikiatri"
    };
    private static final String[] TABEL_MEDIS_RANAP_SMC={
        "penilaian_medis_ranap","penilaian_medis_ranap_jantung","penilaian_medis_ranap_kandungan","penilaian_medis_ranap_neonatus","penilaian_medis_ranap_psikiatrik"
    };
    private static final String[] TABEL_PERAWAT_RANAP_SMC={
        "penilaian_awal_keperawatan_ranap","penilaian_awal_keperawatan_kebidanan_ranap","penilaian_awal_keperawatan_ranap_bayi","penilaian_awal_keperawatan_ranap_neonatus"
    };
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0,adasoapiralan=0,tidakadasoapiralan=0,adasoapiranap=0,tidakadasoapiranap=0,adaresumeralan=0,tidakadaresumeralan=0,
            adaresumeranap=0,tidakadaresumeranap=0,adatriaseigd=0,tidakadatriaseigd=0,adaaskepigd=0,tidakadaaskepigd=0,adaicd10=0,tidakadaicd10=0,
            adaicd9=0,tidakadaicd9=0;
    private String soapiralan="",soapiranap="",resumeralan="",resumeranap="",pilihan="",triaseigd="",askepigd="",icd10="",icd9="";
    private StringBuilder htmlContent;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /** Creates new form DlgLhtBiaya
     * @param parent
     * @param modal */
    public DlgStatusDataRM(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(885,674);

        komponenRalanAktifSmc=muatPengaturanSmc("ralan",KOMPONEN_RALAN_SMC.length);
        komponenRanapAktifSmc=muatPengaturanSmc("ranap",KOMPONEN_RANAP_SMC.length);
        /*
        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","Tanggal","Dokter Dituju","Nomer RM","Pasien","Poliklinik","Status","SOAPI Ralan","SOAPI Ranap","Resume Ralan","Resume Ranap","Triase IGD","Askep IGD","ICD 10","ICD 9"
        }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        */
        tabMode=new DefaultTableModel(null,kolomSmc(IDENTITAS_RALAN_SMC,KOMPONEN_RALAN_SMC,komponenRalanAktifSmc)){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tabModeRanapSmc=new DefaultTableModel(null,kolomSmc(IDENTITAS_RANAP_SMC,KOMPONEN_RANAP_SMC,komponenRanapAktifSmc)){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbBangsal.setModel(tabMode);

        tbBangsal.setPreferredScrollableViewportSize(new Dimension(800,800));
        tbBangsal.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        tbRanapSmc.setModel(tabModeRanapSmc);
        tbRanapSmc.setPreferredScrollableViewportSize(new Dimension(800,800));
        tbRanapSmc.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        /*
        for (i = 0; i < 15; i++) {
            TableColumn column = tbBangsal.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(65);
            }else if(i==2){
                column.setPreferredWidth(150);
            }else if(i==3){
                column.setPreferredWidth(65);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(130);
            }else if(i==6){
                column.setPreferredWidth(43);
            }else if(i==7){
                column.setPreferredWidth(70);
            }else if(i==8){
                column.setPreferredWidth(75);
            }else if(i==9){
                column.setPreferredWidth(78);
            }else if(i==10){
                column.setPreferredWidth(80);
            }else if(i==11){
                column.setPreferredWidth(64);
            }else if(i==12){
                column.setPreferredWidth(64);
            }else if(i==13){
                column.setPreferredWidth(54);
            }else if(i==14){
                column.setPreferredWidth(54);
            }
        }
        */
        aturLebarKolomSmc(tbBangsal,lebarSmc(LEBAR_IDENTITAS_RALAN_SMC,LEBAR_KOMPONEN_RALAN_SMC,komponenRalanAktifSmc));
        aturLebarKolomSmc(tbRanapSmc,lebarSmc(LEBAR_IDENTITAS_RANAP_SMC,LEBAR_KOMPONEN_RANAP_SMC,komponenRanapAktifSmc));
        //tbBangsal.setDefaultRenderer(Object.class, new WarnaTable());
        tbBangsal.setDefaultRenderer(Object.class,new WarnaKelengkapanSmc());
        tbRanapSmc.setDefaultRenderer(Object.class,new WarnaKelengkapanSmc());

        TCari.setDocument(new batasInput((int)90).getKata(TCari));
        ChkInput.setSelected(false);
        isForm();
        MnInputDiagnosa.setEnabled(akses.getdiagnosa_pasien());
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        TKd = new widget.TextBox();
        kdpoli = new widget.TextBox();
        kdpenjab = new widget.TextBox();
        jPopupMenu1 = new widget.PopupMenu();
        MnInputDiagnosa = new widget.MenuItem();
        internalFrame1 = new widget.InternalFrame();
        TabRMSmc = new widget.TabPane();
        Scroll = new widget.ScrollPane();
        tbBangsal = new widget.Table();
        ScrollRanapSmc = new widget.ScrollPane();
        tbRanapSmc = new widget.Table();
        panelGlass5 = new widget.panelisi();
        label11 = new widget.Label();
        Tgl1 = new widget.Tanggal();
        label18 = new widget.Label();
        Tgl2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        BtnPengaturanSmc = new widget.Button();
        jLabel7 = new widget.Label();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        FormInput = new widget.panelisi();
        label17 = new widget.Label();
        nmpoli = new widget.TextBox();
        BtnSeek2 = new widget.Button();
        label19 = new widget.Label();
        nmpenjab = new widget.TextBox();
        BtnSeek3 = new widget.Button();
        jLabel18 = new widget.Label();
        Status = new widget.ComboBox();

        TKd.setForeground(new java.awt.Color(255, 255, 255));
        TKd.setName("TKd"); // NOI18N

        kdpoli.setEditable(false);
        kdpoli.setName("kdpoli"); // NOI18N
        kdpoli.setPreferredSize(new java.awt.Dimension(75, 23));
        kdpoli.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                kdpoliKeyPressed(evt);
            }
        });

        kdpenjab.setEditable(false);
        kdpenjab.setName("kdpenjab"); // NOI18N
        kdpenjab.setPreferredSize(new java.awt.Dimension(75, 23));
        kdpenjab.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                kdpenjabKeyPressed(evt);
            }
        });

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnInputDiagnosa.setBackground(new java.awt.Color(255, 255, 254));
        MnInputDiagnosa.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnInputDiagnosa.setForeground(new java.awt.Color(50, 50, 50));
        MnInputDiagnosa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnInputDiagnosa.setText("Input Diagnosa Pasien");
        MnInputDiagnosa.setName("MnInputDiagnosa"); // NOI18N
        MnInputDiagnosa.setPreferredSize(new java.awt.Dimension(190, 26));
        MnInputDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnInputDiagnosaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnInputDiagnosa);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Status Data Rekam Medis Pasien ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        TabRMSmc.setBackground(new java.awt.Color(255, 255, 253));
        TabRMSmc.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(241, 246, 236)));
        TabRMSmc.setForeground(new java.awt.Color(50, 50, 50));
        TabRMSmc.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        TabRMSmc.setName("TabRMSmc"); // NOI18N

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbBangsal.setComponentPopupMenu(jPopupMenu1);
        tbBangsal.setName("tbBangsal"); // NOI18N
        tbBangsal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbBangsalMouseClicked(evt);
            }
        });
        tbBangsal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbBangsalKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbBangsal);

        TabRMSmc.addTab("Rawat Jalan", Scroll);

        ScrollRanapSmc.setName("ScrollRanapSmc"); // NOI18N
        ScrollRanapSmc.setOpaque(true);

        tbRanapSmc.setComponentPopupMenu(jPopupMenu1);
        tbRanapSmc.setName("tbRanapSmc"); // NOI18N
        tbRanapSmc.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbRanapSmcMouseClicked(evt);
            }
        });
        tbRanapSmc.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbRanapSmcKeyPressed(evt);
            }
        });
        ScrollRanapSmc.setViewportView(tbRanapSmc);

        TabRMSmc.addTab("Rawat Inap", ScrollRanapSmc);

        internalFrame1.add(TabRMSmc, java.awt.BorderLayout.CENTER);

        panelGlass5.setName("panelGlass5"); // NOI18N
        panelGlass5.setPreferredSize(new java.awt.Dimension(55, 55));
        panelGlass5.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        label11.setText("Tanggal :");
        label11.setName("label11"); // NOI18N
        label11.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass5.add(label11);

        Tgl1.setDisplayFormat("dd-MM-yyyy");
        Tgl1.setName("Tgl1"); // NOI18N
        Tgl1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass5.add(Tgl1);

        label18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        label18.setText("s.d.");
        label18.setName("label18"); // NOI18N
        label18.setPreferredSize(new java.awt.Dimension(25, 23));
        panelGlass5.add(label18);

        Tgl2.setDisplayFormat("dd-MM-yyyy");
        Tgl2.setName("Tgl2"); // NOI18N
        Tgl2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass5.add(Tgl2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass5.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(155, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass5.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setToolTipText("Alt+2");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass5.add(BtnCari);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass5.add(BtnAll);

        BtnPengaturanSmc.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/73.png"))); // NOI18N
        BtnPengaturanSmc.setMnemonic('P');
        BtnPengaturanSmc.setToolTipText("Pengaturan komponen kelengkapan (Alt+P)");
        BtnPengaturanSmc.setName("BtnPengaturanSmc"); // NOI18N
        BtnPengaturanSmc.setPreferredSize(new java.awt.Dimension(30, 30));
        BtnPengaturanSmc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPengaturanSmcActionPerformed(evt);
            }
        });
        panelGlass5.add(BtnPengaturanSmc);

        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(30, 23));
        panelGlass5.add(jLabel7);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        BtnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPrintKeyPressed(evt);
            }
        });
        panelGlass5.add(BtnPrint);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass5.add(BtnKeluar);

        internalFrame1.add(panelGlass5, java.awt.BorderLayout.PAGE_END);

        PanelInput.setBackground(new java.awt.Color(255, 255, 255));
        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 65));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setText(".: Filter Data");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        PanelInput.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 104));
        FormInput.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        label17.setText("Asal Poli :");
        label17.setName("label17"); // NOI18N
        label17.setPreferredSize(new java.awt.Dimension(60, 23));
        FormInput.add(label17);

        nmpoli.setEditable(false);
        nmpoli.setName("nmpoli"); // NOI18N
        nmpoli.setPreferredSize(new java.awt.Dimension(190, 23));
        FormInput.add(nmpoli);

        BtnSeek2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnSeek2.setToolTipText("Alt+3");
        BtnSeek2.setName("BtnSeek2"); // NOI18N
        BtnSeek2.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnSeek2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSeek2ActionPerformed(evt);
            }
        });
        BtnSeek2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSeek2KeyPressed(evt);
            }
        });
        FormInput.add(BtnSeek2);

        label19.setText("Cara Bayar :");
        label19.setName("label19"); // NOI18N
        label19.setPreferredSize(new java.awt.Dimension(100, 23));
        FormInput.add(label19);

        nmpenjab.setEditable(false);
        nmpenjab.setName("nmpenjab"); // NOI18N
        nmpenjab.setPreferredSize(new java.awt.Dimension(190, 23));
        FormInput.add(nmpenjab);

        BtnSeek3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnSeek3.setToolTipText("Alt+3");
        BtnSeek3.setName("BtnSeek3"); // NOI18N
        BtnSeek3.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnSeek3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSeek3ActionPerformed(evt);
            }
        });
        BtnSeek3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSeek3KeyPressed(evt);
            }
        });
        FormInput.add(BtnSeek3);

        jLabel18.setText("Kelengkapan :");
        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(85, 23));
        FormInput.add(jLabel18);

        Status.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Belum Lengkap", "Lengkap" }));
        Status.setLightWeightPopupEnabled(false);
        Status.setName("Status"); // NOI18N
        Status.setPreferredSize(new java.awt.Dimension(115, 23));
        FormInput.add(Status);

        PanelInput.add(FormInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        /*
        if(ceksukses==false){
            if(tabMode.getRowCount()==0){
                JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
                BtnPrint.requestFocus();
            }else if(tabMode.getRowCount()!=0){
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                try {
                    File g = new File("file2.css");
                    BufferedWriter bg = new BufferedWriter(new FileWriter(g));
                    bg.write(
                            ".isi td{border-right: 1px solid #e2e7dd;font: 11px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                            ".isi2 td{font: 11px tahoma;height:12px;background: #ffffff;color:#323232;}"+
                            ".isi3 td{border-right: 1px solid #e2e7dd;font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                            ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    );
                    bg.close();

                    File f;
                    BufferedWriter bw;

                    pilihan = (String)JOptionPane.showInputDialog(null,"Silahkan pilih laporan..!","Pilihan Cetak",JOptionPane.QUESTION_MESSAGE,null,new Object[]{"Laporan 1 (HTML)","Laporan 2 (WPS)","Laporan 3 (Excel)","Laporan 4 (CSV)"},"Laporan 1 (HTML)");
                    if(pilihan==null){
                        pilihan="";
                    }
                    switch (pilihan) {
                        case "Laporan 1 (HTML)":
                                htmlContent = new StringBuilder();
                                htmlContent.append(
                                    "<tr class='isi'>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='105px'>No.Rawat</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Tanggal</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Dokter Dituju</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Nomer RM</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Pasien</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='130px'>Poliklinik</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='43px'>Status</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Triase IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Askep IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 10</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 9</td>"+
                                    "</tr>"
                                );
                                for(i=0;i<tabMode.getRowCount();i++){
                                    htmlContent.append(
                                        "<tr class='isi'>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,0)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,1)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,2)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,3)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,4)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,5)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,6)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,7)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,8)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,9)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,10)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,11)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,12)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,13)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,14)+"</td>"+
                                        "</tr>"
                                    );
                                }

                                f = new File("StatusDataRM.html");
                                bw = new BufferedWriter(new FileWriter(f));
                                bw.write("<html>"+
                                            "<head><link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" /></head>"+
                                            "<body>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    "<tr class='isi2'>"+
                                                        "<td valign='top' align='center'>"+
                                                            "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                            akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                            akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                            "<font size='2' face='Tahoma'>REKAP STATUS DATA RM PERIODE "+Tgl1.getSelectedItem()+" s.d. "+Tgl2.getSelectedItem()+"<br><br></font>"+
                                                        "</td>"+
                                                   "</tr>"+
                                                "</table>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    htmlContent.toString()+
                                                "</table>"+
                                            "</body>"+
                                         "</html>"
                                );
                                htmlContent=null;

                                bw.close();
                                Desktop.getDesktop().browse(f.toURI());
                            break;
                        case "Laporan 2 (WPS)":
                                htmlContent = new StringBuilder();
                                htmlContent.append(
                                    "<tr class='isi'>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='105px'>No.Rawat</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Tanggal</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Dokter Dituju</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Nomer RM</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Pasien</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='130px'>Poliklinik</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='43px'>Status</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Triase IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Askep IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 10</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 9</td>"+
                                    "</tr>"
                                );
                                for(i=0;i<tabMode.getRowCount();i++){
                                    htmlContent.append(
                                        "<tr class='isi'>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,0)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,1)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,2)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,3)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,4)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,5)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,6)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,7)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,8)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,9)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,10)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,11)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,12)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,13)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,14)+"</td>"+
                                        "</tr>"
                                    );
                                }

                                f = new File("StatusDataRM.wps");
                                bw = new BufferedWriter(new FileWriter(f));
                                bw.write("<html>"+
                                            "<head><link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" /></head>"+
                                            "<body>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    "<tr class='isi2'>"+
                                                        "<td valign='top' align='center'>"+
                                                            "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                            akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                            akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                            "<font size='2' face='Tahoma'>REKAP STATUS DATA RM PERIODE "+Tgl1.getSelectedItem()+" s.d. "+Tgl2.getSelectedItem()+"<br><br></font>"+
                                                        "</td>"+
                                                   "</tr>"+
                                                "</table>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    htmlContent.toString()+
                                                "</table>"+
                                            "</body>"+
                                         "</html>"
                                );
                                htmlContent=null;

                                bw.close();
                                Valid.panggilUrl2(f.toString());
                            break;
                        case "Laporan 3 (Excel)":
                                htmlContent = new StringBuilder();
                                htmlContent.append(
                                    "<tr class='isi'>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='105px'>No.Rawat</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Tanggal</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Dokter Dituju</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='65px'>Nomer RM</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='150px'>Pasien</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='130px'>Poliklinik</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='43px'>Status</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>SOAPI Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ralan</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Resume Ranap</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Triase IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='70px'>Askep IGD</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 10</td>"+
                                        "<td valign='middle' bgcolor='#FFFAFA' align='center' width='54px'>ICD 9</td>"+
                                    "</tr>"
                                );
                                for(i=0;i<tabMode.getRowCount();i++){
                                    htmlContent.append(
                                        "<tr class='isi'>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,0)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,1)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,2)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,3)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,4)+"</td>"+
                                            "<td valign='top'>"+tabMode.getValueAt(i,5)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,6)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,7)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,8)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,9)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,10)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,11)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,12)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,13)+"</td>"+
                                            "<td valign='top' align='center'>"+tabMode.getValueAt(i,14)+"</td>"+
                                        "</tr>"
                                    );
                                }

                                f = new File("StatusDataRM.xls");
                                bw = new BufferedWriter(new FileWriter(f));
                                bw.write("<html>"+
                                            "<head><link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" /></head>"+
                                            "<body>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    "<tr class='isi2'>"+
                                                        "<td valign='top' align='center'>"+
                                                            "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                            akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                            akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                            "<font size='2' face='Tahoma'>REKAP STATUS DATA RM PERIODE "+Tgl1.getSelectedItem()+" s.d. "+Tgl2.getSelectedItem()+"<br><br></font>"+
                                                        "</td>"+
                                                   "</tr>"+
                                                "</table>"+
                                                "<table width='1408px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                                    htmlContent.toString()+
                                                "</table>"+
                                            "</body>"+
                                         "</html>"
                                );
                                htmlContent=null;

                                bw.close();
                                Valid.panggilUrl2(f.toString());
                            break;
                        case "Laporan 4 (CSV)":
                                htmlContent = new StringBuilder();
                                htmlContent.append(
                                    "\"No.Rawat\";\"Tanggal\";\"Dokter Dituju\";\"Nomer RM\";\"Pasien\";\"Poliklinik\";\"Status\";\"SOAPI Ralan\";\"SOAPI Ranap\";\"Resume Ralan\";\"Resume Ranap\";\"Triase IGD\";\"Askep IGD\";\"ICD 10\";\"ICD 9\"\n"
                                );
                                for(i=0;i<tabMode.getRowCount();i++){
                                    htmlContent.append(
                                        "\""+tabMode.getValueAt(i,0)+"\";\""+tabMode.getValueAt(i,1)+"\";\""+tabMode.getValueAt(i,2)+"\";\""+tabMode.getValueAt(i,3)+"\";\""+tabMode.getValueAt(i,4)+"\";"+
                                        "\""+tabMode.getValueAt(i,5)+"\";\""+tabMode.getValueAt(i,6)+"\";\""+tabMode.getValueAt(i,7)+"\";\""+tabMode.getValueAt(i,8)+"\";\""+tabMode.getValueAt(i,9)+"\";"+
                                        "\""+tabMode.getValueAt(i,10)+"\";\""+tabMode.getValueAt(i,11)+"\";\""+tabMode.getValueAt(i,12)+"\";\""+tabMode.getValueAt(i,13)+"\";\""+tabMode.getValueAt(i,14)+"\"\n"
                                    );
                                }

                                f = new File("StatusDataRM.csv");
                                bw = new BufferedWriter(new FileWriter(f));
                                bw.write(htmlContent.toString());
                                htmlContent=null;

                                bw.close();
                                Valid.panggilUrl2(f.toString());
                            break;
                    }
                } catch (Exception e) {
                }
                this.setCursor(Cursor.getDefaultCursor());
            }
        }else{
            JOptionPane.showMessageDialog(null,"Masih proses menampilkan data, harap tunggu terlebih dahulu...!");
        }
        */
        if(ceksukses){
            JOptionPane.showMessageDialog(null,"Proses loading data belum selesai, silahkan tunggu hingga proses loading selesai...!!!!");
            return;
        }
        //if(tabMode.getRowCount()==0){
        if(tabelAktifSmc().getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnPrint.requestFocus();
        //}else if(tabMode.getRowCount()!=0){
        }else{
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            try {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File("file2.css")))) {
                    bw.write(".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}.head td{border-right: 1px solid #777777;font: 8.5px tahoma;height:10px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}.isi a{text-decoration:none;color:#8b9b95;padding:0 0 0 0px;font-family: Tahoma;font-size: 8.5px;}.isi2 td{font: 8.5px tahoma;height:12px;background: #ffffff;color:#323232;}.isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}.isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}");
                    bw.flush();
                }
                String pilihan = (String) JOptionPane.showInputDialog(null, "Silahkan pilih laporan..!", "Pilihan Cetak", JOptionPane.QUESTION_MESSAGE, null, new Object[] {
                    "Laporan 1 (HTML)", "Laporan 2 (WPS)", "Laporan 3 (CSV)", "Laporan 4 (XLSX)"
                }, "Laporan 1 (HTML)");
                String jenisSmc=TabRMSmc.getTitleAt(TabRMSmc.getSelectedIndex()).toUpperCase();
                switch (pilihan) {
                    case "Laporan 1 (HTML)":
                        //Valid.exportHtmlSmc("StatusDataRM.html", "REKAP STATUS DATA REKAM MEDIS PASIEN PERIODE " + Tgl1.getSelectedItem().toString() + " s.d. " + Tgl2.getSelectedItem().toString(), tbBangsal);
                        Valid.exportHtmlSmc("StatusDataRM.html", "REKAP STATUS DATA REKAM MEDIS PASIEN " + jenisSmc + " PERIODE " + Tgl1.getSelectedItem().toString() + " s.d. " + Tgl2.getSelectedItem().toString(), tabelAktifSmc());
                        break;
                    case "Laporan 2 (WPS)":
                        //Valid.exportWPSSmc("StatusDataRM.wps", "REKAP STATUS DATA REKAM MEDIS PASIEN PERIODE " + Tgl1.getSelectedItem().toString() + " s.d. " + Tgl2.getSelectedItem().toString(), tbBangsal);
                        Valid.exportWPSSmc("StatusDataRM.wps", "REKAP STATUS DATA REKAM MEDIS PASIEN " + jenisSmc + " PERIODE " + Tgl1.getSelectedItem().toString() + " s.d. " + Tgl2.getSelectedItem().toString(), tabelAktifSmc());
                        break;
                    case "Laporan 3 (CSV)":
                        //Valid.exportCSVSmc("StatusDataRM.csv", tbBangsal);
                        Valid.exportCSVSmc("StatusDataRM.csv", tabelAktifSmc());
                        break;
                    case "Laporan 4 (XLSX)":
                        //Valid.exportXlsxSmc("StatusDataRM.xlsx", tbBangsal);
                        Valid.exportXlsxSmc("StatusDataRM.xlsx", tabelAktifSmc());
                        break;
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : "+e);
            }
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            //Valid.pindah(evt, BtnHapus, BtnAll);
        }
    }//GEN-LAST:event_BtnPrintKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnKeluar,TKd);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void tbBangsalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbBangsalMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
    }//GEN-LAST:event_tbBangsalMouseClicked

    private void tbBangsalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbBangsalKeyPressed
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbBangsalKeyPressed

    private void tbRanapSmcMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbRanapSmcMouseClicked
        if(tabModeRanapSmc.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
    }//GEN-LAST:event_tbRanapSmcMouseClicked

    private void tbRanapSmcKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbRanapSmcKeyPressed
        if(tabModeRanapSmc.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbRanapSmcKeyPressed

    private void BtnPengaturanSmcActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPengaturanSmcActionPerformed
        JDialog dialog=new JDialog(this,"Pengaturan Komponen Kelengkapan",true);
        widget.CekBox[] pilihanRalan=new widget.CekBox[KOMPONEN_RALAN_SMC.length];
        widget.CekBox[] pilihanRanap=new widget.CekBox[KOMPONEN_RANAP_SMC.length];
        JPanel isi=new JPanel(new GridLayout(1,2,8,0));
        isi.setBackground(new Color(255,255,253));
        isi.setBorder(BorderFactory.createEmptyBorder(8,8,4,8));
        isi.add(panelKelompokSmc("Kelompok 1 : Rawat Jalan",KOMPONEN_RALAN_SMC,komponenRalanAktifSmc,pilihanRalan));
        isi.add(panelKelompokSmc("Kelompok 2 : Rawat Inap",KOMPONEN_RANAP_SMC,komponenRanapAktifSmc,pilihanRanap));
        widget.Button simpan=new widget.Button();
        simpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png")));
        simpan.setText("Simpan");
        simpan.setPreferredSize(new Dimension(100,30));
        widget.Button batal=new widget.Button();
        batal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png")));
        batal.setText("Batal");
        batal.setPreferredSize(new Dimension(100,30));
        JPanel tombol=new JPanel(new FlowLayout(FlowLayout.RIGHT,5,5));
        tombol.setBackground(new Color(255,255,253));
        tombol.add(simpan);
        tombol.add(batal);
        simpan.addActionListener((ActionEvent e) -> {
            boolean[] ralan=ambilPilihanSmc(pilihanRalan);
            boolean[] ranap=ambilPilihanSmc(pilihanRanap);
            if(!adaYangAktifSmc(ralan)||!adaYangAktifSmc(ranap)){
                JOptionPane.showMessageDialog(dialog,"Minimal satu komponen harus aktif pada setiap kelompok...!!!!");
                return;
            }
            komponenRalanAktifSmc=ralan;
            komponenRanapAktifSmc=ranap;
            simpanPengaturanSmc("ralan",ralan);
            simpanPengaturanSmc("ranap",ranap);
            dialog.dispose();
            Valid.tabelKosong(tabMode);
            Valid.tabelKosong(tabModeRanapSmc);
            terapkanKolomSmc();
            runBackground(() ->tampil());
        });
        batal.addActionListener((ActionEvent e) -> dialog.dispose());
        dialog.getContentPane().setBackground(new Color(255,255,253));
        dialog.getContentPane().add(isi,BorderLayout.CENTER);
        dialog.getContentPane().add(tombol,BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(internalFrame1);
        dialog.setVisible(true);
    }//GEN-LAST:event_BtnPengaturanSmcActionPerformed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
       runBackground(() ->tampil());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            runBackground(() ->tampil());
            this.setCursor(Cursor.getDefaultCursor());
        }else{
            Valid.pindah(evt, TKd, BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        kdpoli.setText("");
        nmpoli.setText("");
        kdpenjab.setText("");
        nmpenjab.setText("");
        Status.setSelectedIndex(0);
        runBackground(() ->tampil());
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnAllActionPerformed(null);
        }else{

        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void kdpoliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_kdpoliKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            Sequel.cariIsi("select poliklinik.nm_poli from poliklinik where poliklinik.kd_poli=?", nmpoli,kdpoli.getText());
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnAll.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Tgl2.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            BtnSeek2ActionPerformed(null);
        }
    }//GEN-LAST:event_kdpoliKeyPressed

    private void BtnSeek2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSeek2ActionPerformed
        DlgCariPoli poli=new DlgCariPoli(null,false);
        poli.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(poli.getTable().getSelectedRow()!= -1){
                    kdpoli.setText(poli.getTable().getValueAt(poli.getTable().getSelectedRow(),0).toString());
                    nmpoli.setText(poli.getTable().getValueAt(poli.getTable().getSelectedRow(),1).toString());
                }
                kdpoli.requestFocus();
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {poli.emptTeks();}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        });
        poli.isCek();
        poli.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        poli.setLocationRelativeTo(internalFrame1);
        poli.setAlwaysOnTop(false);
        poli.setVisible(true);
    }//GEN-LAST:event_BtnSeek2ActionPerformed

    private void BtnSeek2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSeek2KeyPressed
        //Valid.pindah(evt,DTPCari2,TCari);
    }//GEN-LAST:event_BtnSeek2KeyPressed

    private void kdpenjabKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_kdpenjabKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            Sequel.cariIsi("select penjab.png_jawab from penjab where penjab.kd_pj=?", nmpenjab,kdpenjab.getText());
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            Sequel.cariIsi("select penjab.png_jawab from penjab where penjab.kd_pj=?", nmpenjab,kdpenjab.getText());
            BtnAll.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Sequel.cariIsi("select penjab.png_jawab from penjab where penjab.kd_pj=?", nmpenjab,kdpenjab.getText());
            Tgl2.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            BtnSeek2ActionPerformed(null);
        }
    }//GEN-LAST:event_kdpenjabKeyPressed

    private void BtnSeek3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSeek3ActionPerformed
        DlgCariCaraBayar penjab=new DlgCariCaraBayar(null,false);
        penjab.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(penjab.getTable().getSelectedRow()!= -1){
                    kdpenjab.setText(penjab.getTable().getValueAt(penjab.getTable().getSelectedRow(),1).toString());
                    nmpenjab.setText(penjab.getTable().getValueAt(penjab.getTable().getSelectedRow(),2).toString());
                }
                kdpenjab.requestFocus();
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {penjab.emptTeks();}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        });

        penjab.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    penjab.dispose();
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        penjab.isCek();
        penjab.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        penjab.setLocationRelativeTo(internalFrame1);
        penjab.setAlwaysOnTop(false);
        penjab.setVisible(true);
    }//GEN-LAST:event_BtnSeek3ActionPerformed

    private void BtnSeek3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSeek3KeyPressed
        //Valid.pindah(evt,DTPCari2,TCari);
    }//GEN-LAST:event_BtnSeek3KeyPressed

    private void MnInputDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnInputDiagnosaActionPerformed
        /*
        if(tbBangsal.getSelectedRow()!= -1){
            DlgDiagnosaPenyakit penyakit=new DlgDiagnosaPenyakit(null,false);
            penyakit.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            penyakit.setLocationRelativeTo(internalFrame1);
            penyakit.isCek();
            penyakit.setNoRm(tbBangsal.getValueAt(tbBangsal.getSelectedRow(),0).toString(),Tgl1.getDate(),Tgl2.getDate(),tbBangsal.getValueAt(tbBangsal.getSelectedRow(),6).toString());
            penyakit.setVisible(true);
        }
        */
        JTable tabel=tabelAktifSmc();
        if((tabel.getSelectedRow()!= -1)&&(!tabel.getValueAt(tabel.getSelectedRow(),0).toString().equals(""))){
            DlgDiagnosaPenyakit penyakit=new DlgDiagnosaPenyakit(null,false);
            penyakit.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            penyakit.setLocationRelativeTo(internalFrame1);
            penyakit.isCek();
            penyakit.setNoRm(tabel.getValueAt(tabel.getSelectedRow(),0).toString(),Tgl1.getDate(),Tgl2.getDate(),TabRMSmc.getSelectedIndex()==0?"Ralan":"Ranap");
            penyakit.setVisible(true);
        }
    }//GEN-LAST:event_MnInputDiagnosaActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
        }
    }//GEN-LAST:event_formWindowOpened

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgStatusDataRM dialog = new DlgStatusDataRM(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnPengaturanSmc;
    private widget.Button BtnPrint;
    private widget.Button BtnSeek2;
    private widget.Button BtnSeek3;
    private widget.CekBox ChkInput;
    private widget.panelisi FormInput;
    private widget.MenuItem MnInputDiagnosa;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane ScrollRanapSmc;
    private widget.ComboBox Status;
    private widget.TextBox TCari;
    private widget.TextBox TKd;
    private widget.TabPane TabRMSmc;
    private widget.Tanggal Tgl1;
    private widget.Tanggal Tgl2;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel18;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.PopupMenu jPopupMenu1;
    private widget.TextBox kdpenjab;
    private widget.TextBox kdpoli;
    private widget.Label label11;
    private widget.Label label17;
    private widget.Label label18;
    private widget.Label label19;
    private widget.TextBox nmpenjab;
    private widget.TextBox nmpoli;
    private widget.panelisi panelGlass5;
    private widget.Table tbBangsal;
    private widget.Table tbRanapSmc;
    // End of variables declaration//GEN-END:variables

    /*
    public void tampil(){
        try{
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            Valid.tabelKosong(tabMode);
            ps=koneksi.prepareStatement(
                "select reg_periksa.no_rawat,reg_periksa.tgl_registrasi,dokter.nm_dokter,reg_periksa.no_rkm_medis,pasien.nm_pasien,poliklinik.nm_poli,reg_periksa.status_lanjut "+
                "from reg_periksa inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join penjab on reg_periksa.kd_pj=penjab.kd_pj where  "+
                "concat(reg_periksa.kd_poli,poliklinik.nm_poli) like ? and concat(reg_periksa.kd_pj,penjab.png_jawab) like ? "+
                "and reg_periksa.tgl_registrasi between ? and ? and reg_periksa.status_lanjut like ? "+
                (TCari.getText().equals("")?"":"and (reg_periksa.no_rawat like ? or dokter.nm_dokter like ? or reg_periksa.no_rkm_medis like ? or "+
                "pasien.nm_pasien like ? or poliklinik.nm_poli like ? or penjab.png_jawab like ?) ")+"order by reg_periksa.tgl_registrasi");
            try {
                ps.setString(1,"%"+kdpoli.getText()+nmpoli.getText()+"%");
                ps.setString(2,"%"+kdpenjab.getText()+nmpenjab.getText()+"%");
                ps.setString(3,Valid.SetTgl(Tgl1.getSelectedItem()+""));
                ps.setString(4,Valid.SetTgl(Tgl2.getSelectedItem()+""));
                ps.setString(5,"%"+Status.getSelectedItem().toString().replaceAll("Semua","")+"%");
                if(!TCari.getText().trim().equals("")){
                    ps.setString(6,"%"+TCari.getText().trim()+"%");
                    ps.setString(7,"%"+TCari.getText().trim()+"%");
                    ps.setString(8,"%"+TCari.getText().trim()+"%");
                    ps.setString(9,"%"+TCari.getText().trim()+"%");
                    ps.setString(10,"%"+TCari.getText().trim()+"%");
                    ps.setString(11,"%"+TCari.getText().trim()+"%");
                }

                rs=ps.executeQuery();
                adasoapiralan=0;tidakadasoapiralan=0;adasoapiranap=0;tidakadasoapiranap=0;adaresumeralan=0;tidakadaresumeralan=0;adaresumeranap=0;tidakadaresumeranap=0;
                adatriaseigd=0;tidakadatriaseigd=0;adaaskepigd=0;tidakadaaskepigd=0;adaicd10=0;tidakadaicd10=0;adaicd9=0;tidakadaicd9=0;
                while(rs.next()){
                    soapiralan=Sequel.cariIsi("select if(count(pemeriksaan_ralan.no_rawat)>0,'Ada','Tidak Ada') from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat=?",rs.getString("no_rawat"));
                    if(soapiralan.equals("Ada")){
                        adasoapiralan++;
                    }else{
                        tidakadasoapiralan++;
                    }
                    soapiranap=Sequel.cariIsi("select if(count(pemeriksaan_ranap.no_rawat)>0,'Ada','Tidak Ada') from pemeriksaan_ranap where pemeriksaan_ranap.no_rawat=?",rs.getString("no_rawat"));
                    if(soapiranap.equals("Ada")){
                        adasoapiranap++;
                    }else{
                        tidakadasoapiranap++;
                    }
                    resumeralan=Sequel.cariIsi("select if(count(resume_pasien.no_rawat)>0,'Ada','Tidak Ada') from resume_pasien where resume_pasien.no_rawat=?",rs.getString("no_rawat"));
                    if(resumeralan.equals("Ada")){
                        adaresumeralan++;
                    }else{
                        tidakadaresumeralan++;
                    }
                    resumeranap=Sequel.cariIsi("select if(count(resume_pasien_ranap.no_rawat)>0,'Ada','Tidak Ada') from resume_pasien_ranap where resume_pasien_ranap.no_rawat=?",rs.getString("no_rawat"));
                    if(resumeranap.equals("Ada")){
                        adaresumeranap++;
                    }else{
                        tidakadaresumeranap++;
                    }
                    triaseigd=Sequel.cariIsi("select if(count(data_triase_igd.no_rawat)>0,'Ada','Tidak Ada') from data_triase_igd where data_triase_igd.no_rawat=?",rs.getString("no_rawat"));
                    if(triaseigd.equals("Ada")){
                        adatriaseigd++;
                    }else{
                        tidakadatriaseigd++;
                    }
                    askepigd=Sequel.cariIsi("select if(count(penilaian_awal_keperawatan_igd.no_rawat)>0,'Ada','Tidak Ada') from penilaian_awal_keperawatan_igd where penilaian_awal_keperawatan_igd.no_rawat=?",rs.getString("no_rawat"));
                    if(askepigd.equals("Ada")){
                        adaaskepigd++;
                    }else{
                        tidakadaaskepigd++;
                    }
                    icd10=Sequel.cariIsi("select if(count(diagnosa_pasien.no_rawat)>0,'Ada','Tidak Ada') from diagnosa_pasien where diagnosa_pasien.no_rawat=?",rs.getString("no_rawat"));
                    if(icd10.equals("Ada")){
                        adaicd10++;
                    }else{
                        tidakadaicd10++;
                    }
                    icd9=Sequel.cariIsi("select if(count(prosedur_pasien.no_rawat)>0,'Ada','Tidak Ada') from prosedur_pasien where prosedur_pasien.no_rawat=?",rs.getString("no_rawat"));
                    if(icd9.equals("Ada")){
                        adaicd9++;
                    }else{
                        tidakadaicd9++;
                    }
                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("tgl_registrasi"),rs.getString("nm_dokter"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getString("nm_poli"),rs.getString("status_lanjut"),
                        soapiralan,soapiranap,resumeralan,resumeranap,triaseigd,askepigd,icd10,icd9
                    });
                }
                if(tabMode.getRowCount()>0){
                    tabMode.addRow(new Object[]{
                        "","","","","","Status Data Ada",":",adasoapiralan,adasoapiranap,adaresumeralan,adaresumeranap,adatriaseigd,adaaskepigd,adaicd10,adaicd9
                    });
                    tabMode.addRow(new Object[]{
                        "","","","","","Status Data Tidak Ada",":",tidakadasoapiralan,tidakadasoapiranap,tidakadaresumeralan,tidakadaresumeranap,tidakadatriaseigd,tidakadaaskepigd,tidakadaicd10,tidakadaicd9
                    });
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
            this.setCursor(Cursor.getDefaultCursor());
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    */

    public void tampil(){
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampilRalanSmc();
        tampilRanapSmc();
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void tampilRalanSmc(){
        Valid.tabelKosong(tabMode);
        int[] ada=new int[KOMPONEN_RALAN_SMC.length];
        int[] tidak=new int[ada.length];
        String cari=TCari.getText().trim();
        try(PreparedStatement psRalan=koneksi.prepareStatement(
                "select reg_periksa.no_rawat,reg_periksa.tgl_registrasi,dokter.nm_dokter,reg_periksa.no_rkm_medis,pasien.nm_pasien,poliklinik.nm_poli,reg_periksa.status_lanjut,"+
                "reg_periksa.kd_poli='IGDK' as igd,"+
                pilihSmc(komponenRalanAktifSmc[0],adaSmc("pemeriksaan_ralan"),"soapi")+","+
                pilihSmc(komponenRalanAktifSmc[1],adaSmc(TABEL_MEDIS_RALAN_SMC),"medis")+","+
                pilihSmc(komponenRalanAktifSmc[2],adaSmc(TABEL_PERAWAT_RALAN_SMC),"perawat")+","+
                pilihSmc(komponenRalanAktifSmc[3],adaSmc("data_triase_igd"),"triase")+","+
                pilihSmc(komponenRalanAktifSmc[4],"exists(select 1 from diagnosa_pasien where diagnosa_pasien.no_rawat=reg_periksa.no_rawat and diagnosa_pasien.status='Ralan')","icd10")+","+
                pilihSmc(komponenRalanAktifSmc[5],"exists(select 1 from prosedur_pasien where prosedur_pasien.no_rawat=reg_periksa.no_rawat and prosedur_pasien.status='Ralan')","icd9")+","+
                pilihSmc(komponenRalanAktifSmc[5],adaSmc("rawat_jl_dr","rawat_jl_pr","rawat_jl_drpr"),"tindakan")+","+
                pilihSmc(komponenRalanAktifSmc[6],adaSmc("resume_pasien"),"resume")+" "+
                "from reg_periksa inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join penjab on reg_periksa.kd_pj=penjab.kd_pj where "+
                "reg_periksa.status_lanjut='Ralan' and concat(reg_periksa.kd_poli,poliklinik.nm_poli) like ? and concat(reg_periksa.kd_pj,penjab.png_jawab) like ? "+
                "and reg_periksa.tgl_registrasi between ? and ? "+
                (cari.equals("")?"":"and (reg_periksa.no_rawat like ? or dokter.nm_dokter like ? or reg_periksa.no_rkm_medis like ? or "+
                "pasien.nm_pasien like ? or poliklinik.nm_poli like ? or penjab.png_jawab like ?) ")+"order by reg_periksa.tgl_registrasi,reg_periksa.no_rawat")){
            int urut=1;
            psRalan.setString(urut++,"%"+kdpoli.getText()+nmpoli.getText()+"%");
            psRalan.setString(urut++,"%"+kdpenjab.getText()+nmpenjab.getText()+"%");
            psRalan.setString(urut++,Valid.SetTgl(Tgl1.getSelectedItem()+""));
            psRalan.setString(urut++,Valid.SetTgl(Tgl2.getSelectedItem()+""));
            if(!cari.equals("")){
                for(int x=0;x<6;x++){
                    psRalan.setString(urut++,"%"+cari+"%");
                }
            }
            try(ResultSet rsRalan=psRalan.executeQuery()){
                while(rsRalan.next()){
                    boolean igd=rsRalan.getInt("igd")==1;
                    String[] nilai={
                        statusSmc(rsRalan.getInt("soapi")==1,true),
                        statusSmc(rsRalan.getInt("medis")==1,true),
                        statusSmc(rsRalan.getInt("perawat")==1,true),
                        statusSmc(rsRalan.getInt("triase")==1,igd),
                        statusSmc(rsRalan.getInt("icd10")==1,true),
                        statusSmc(rsRalan.getInt("icd9")==1,rsRalan.getInt("tindakan")==1),
                        statusSmc(rsRalan.getInt("resume")==1,true)
                    };
                    tambahBarisSmc(tabMode,new Object[]{
                        rsRalan.getString("no_rawat"),rsRalan.getString("tgl_registrasi"),rsRalan.getString("nm_dokter"),rsRalan.getString("no_rkm_medis"),rsRalan.getString("nm_pasien"),
                        rsRalan.getString("nm_poli"),rsRalan.getString("status_lanjut")
                    },nilai,komponenRalanAktifSmc,ada,tidak);
                }
            }
            tambahRingkasanSmc(tabMode,IDENTITAS_RALAN_SMC.length,komponenRalanAktifSmc,ada,tidak);
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }

    private void tampilRanapSmc(){
        Valid.tabelKosong(tabModeRanapSmc);
        int[] ada=new int[KOMPONEN_RANAP_SMC.length];
        int[] tidak=new int[ada.length];
        String cari=TCari.getText().trim();
        try(PreparedStatement psRanap=koneksi.prepareStatement(
                "select reg_periksa.no_rawat,min(kamar_inap.tgl_masuk) as tgl_masuk,max(kamar_inap.tgl_keluar) as tgl_keluar,dokter.nm_dokter,reg_periksa.no_rkm_medis,pasien.nm_pasien,"+
                "(select bangsal.nm_bangsal from kamar_inap ki inner join kamar on ki.kd_kamar=kamar.kd_kamar inner join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal "+
                "where ki.no_rawat=reg_periksa.no_rawat order by ki.tgl_masuk desc,ki.jam_masuk desc limit 1) as nm_bangsal,"+
                "(select ki.stts_pulang from kamar_inap ki where ki.no_rawat=reg_periksa.no_rawat order by ki.tgl_masuk desc,ki.jam_masuk desc limit 1) as stts_akhir,"+
                "sum(kamar_inap.stts_pulang='-') as masih,reg_periksa.kd_poli='IGDK' as igd,"+
                pilihSmc(komponenRanapAktifSmc[0],adaSmc("pemeriksaan_ranap"),"soapi")+","+
                pilihSmc(komponenRanapAktifSmc[1],adaSmc(TABEL_MEDIS_RANAP_SMC),"medis")+","+
                pilihSmc(komponenRanapAktifSmc[2],adaSmc(TABEL_PERAWAT_RANAP_SMC),"perawat")+","+
                pilihSmc(komponenRanapAktifSmc[3],adaSmc("data_triase_igd"),"triase")+","+
                pilihSmc(komponenRanapAktifSmc[4],"exists(select 1 from diagnosa_pasien where diagnosa_pasien.no_rawat=reg_periksa.no_rawat and diagnosa_pasien.status='Ranap')","icd10")+","+
                pilihSmc(komponenRanapAktifSmc[5],"exists(select 1 from prosedur_pasien where prosedur_pasien.no_rawat=reg_periksa.no_rawat and prosedur_pasien.status='Ranap')","icd9")+","+
                pilihSmc(komponenRanapAktifSmc[5],adaSmc("rawat_inap_dr","rawat_inap_pr","rawat_inap_drpr"),"tindakan")+","+
                pilihSmc(komponenRanapAktifSmc[6],adaSmc("resume_pasien_ranap"),"resume")+","+
                pilihSmc(komponenRanapAktifSmc[7],"exists(select 1 from pasien_mati where pasien_mati.no_rkm_medis=reg_periksa.no_rkm_medis)","kematian")+" "+
                "from reg_periksa inner join kamar_inap on reg_periksa.no_rawat=kamar_inap.no_rawat inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter "+
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli "+
                "inner join penjab on reg_periksa.kd_pj=penjab.kd_pj where "+
                "concat(reg_periksa.kd_poli,poliklinik.nm_poli) like ? and concat(reg_periksa.kd_pj,penjab.png_jawab) like ? "+
                (cari.equals("")?"":"and (reg_periksa.no_rawat like ? or dokter.nm_dokter like ? or reg_periksa.no_rkm_medis like ? or "+
                "pasien.nm_pasien like ? or poliklinik.nm_poli like ? or penjab.png_jawab like ?) ")+
                "group by reg_periksa.no_rawat,dokter.nm_dokter,reg_periksa.no_rkm_medis,pasien.nm_pasien,reg_periksa.kd_poli "+
                "having min(kamar_inap.tgl_masuk)<=? and (sum(kamar_inap.stts_pulang='-')>0 or max(kamar_inap.tgl_keluar)>=?) "+
                "order by min(kamar_inap.tgl_masuk),reg_periksa.no_rawat")){
            int urut=1;
            psRanap.setString(urut++,"%"+kdpoli.getText()+nmpoli.getText()+"%");
            psRanap.setString(urut++,"%"+kdpenjab.getText()+nmpenjab.getText()+"%");
            if(!cari.equals("")){
                for(int x=0;x<6;x++){
                    psRanap.setString(urut++,"%"+cari+"%");
                }
            }
            psRanap.setString(urut++,Valid.SetTgl(Tgl2.getSelectedItem()+""));
            psRanap.setString(urut++,Valid.SetTgl(Tgl1.getSelectedItem()+""));
            try(ResultSet rsRanap=psRanap.executeQuery()){
                while(rsRanap.next()){
                    boolean igd=rsRanap.getInt("igd")==1;
                    boolean masih=rsRanap.getInt("masih")>0;
                    boolean sudahpulang=!masih;
                    boolean meninggal="Meninggal".equals(rsRanap.getString("stts_akhir"));
                    String[] nilai={
                        statusSmc(rsRanap.getInt("soapi")==1,true),
                        statusSmc(rsRanap.getInt("medis")==1,true),
                        statusSmc(rsRanap.getInt("perawat")==1,true),
                        statusSmc(rsRanap.getInt("triase")==1,igd),
                        statusSmc(rsRanap.getInt("icd10")==1,sudahpulang),
                        statusSmc(rsRanap.getInt("icd9")==1,sudahpulang&&rsRanap.getInt("tindakan")==1),
                        statusSmc(rsRanap.getInt("resume")==1,sudahpulang),
                        statusSmc(rsRanap.getInt("kematian")==1,meninggal)
                    };
                    tambahBarisSmc(tabModeRanapSmc,new Object[]{
                        rsRanap.getString("no_rawat"),rsRanap.getString("tgl_masuk"),masih?"-":rsRanap.getString("tgl_keluar"),rsRanap.getString("nm_dokter"),rsRanap.getString("no_rkm_medis"),
                        rsRanap.getString("nm_pasien"),rsRanap.getString("nm_bangsal"),masih?"Masih Dirawat":rsRanap.getString("stts_akhir")
                    },nilai,komponenRanapAktifSmc,ada,tidak);
                }
            }
            tambahRingkasanSmc(tabModeRanapSmc,IDENTITAS_RANAP_SMC.length,komponenRanapAktifSmc,ada,tidak);
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }

    private String adaSmc(String... tabel){
        StringBuilder sql=new StringBuilder("(");
        for(int x=0;x<tabel.length;x++){
            if(x>0){
                sql.append(" or ");
            }
            sql.append("exists(select 1 from ").append(tabel[x]).append(" where ").append(tabel[x]).append(".no_rawat=reg_periksa.no_rawat)");
        }
        return sql.append(")").toString();
    }

    private String statusSmc(boolean ada,boolean berlaku){
        if(ada){
            return "Ada";
        }
        return berlaku?"Tidak Ada":"-";
    }

    private String pilihSmc(boolean aktif,String ekspresi,String alias){
        if(aktif){
            return ekspresi+" as "+alias;
        }
        return "0 as "+alias;
    }

    private void tambahBarisSmc(DefaultTableModel model,Object[] identitas,String[] nilai,boolean[] aktif,int[] ada,int[] tidak){
        int berlaku=0,terisi=0,jumlahAktif=0;
        for(int x=0;x<nilai.length;x++){
            if(!aktif[x]){
                continue;
            }
            jumlahAktif++;
            if("Ada".equals(nilai[x])){
                terisi++;
                berlaku++;
            }else if("Tidak Ada".equals(nilai[x])){
                berlaku++;
            }
        }
        boolean lengkap=terisi==berlaku;
        String filter=Status.getSelectedItem().toString();
        if(("Lengkap".equals(filter)&&!lengkap)||("Belum Lengkap".equals(filter)&&lengkap)){
            return;
        }
        Object[] baris=new Object[identitas.length+jumlahAktif+1];
        System.arraycopy(identitas,0,baris,0,identitas.length);
        int posisi=identitas.length;
        for(int x=0;x<nilai.length;x++){
            if(!aktif[x]){
                continue;
            }
            baris[posisi++]=nilai[x];
            if("Ada".equals(nilai[x])){
                ada[x]++;
            }else if("Tidak Ada".equals(nilai[x])){
                tidak[x]++;
            }
        }
        baris[baris.length-1]=berlaku==0?"-":terisi+"/"+berlaku+" ("+(terisi*100/berlaku)+"%)";
        model.addRow(baris);
    }

    private void tambahRingkasanSmc(DefaultTableModel model,int jumlahIdentitas,boolean[] aktif,int[] ada,int[] tidak){
        if(model.getRowCount()==0){
            return;
        }
        Object[] barisAda=new Object[model.getColumnCount()];
        Object[] barisTidak=new Object[model.getColumnCount()];
        Arrays.fill(barisAda,"");
        Arrays.fill(barisTidak,"");
        barisAda[jumlahIdentitas-2]="Status Data Ada";
        barisAda[jumlahIdentitas-1]=":";
        barisTidak[jumlahIdentitas-2]="Status Data Tidak Ada";
        barisTidak[jumlahIdentitas-1]=":";
        int posisi=jumlahIdentitas;
        for(int x=0;x<ada.length;x++){
            if(!aktif[x]){
                continue;
            }
            barisAda[posisi]=ada[x];
            barisTidak[posisi]=tidak[x];
            posisi++;
        }
        model.addRow(barisAda);
        model.addRow(barisTidak);
    }

    private Object[] kolomSmc(String[] identitas,String[] komponen,boolean[] aktif){
        ArrayList<Object> kolom=new ArrayList<>(Arrays.asList((Object[])identitas));
        for(int x=0;x<komponen.length;x++){
            if(aktif[x]){
                kolom.add(komponen[x]);
            }
        }
        kolom.add(KOLOM_KELENGKAPAN_SMC);
        return kolom.toArray();
    }

    private int[] lebarSmc(int[] identitas,int[] komponen,boolean[] aktif){
        ArrayList<Integer> lebar=new ArrayList<>();
        for(int x=0;x<identitas.length;x++){
            lebar.add(identitas[x]);
        }
        for(int x=0;x<komponen.length;x++){
            if(aktif[x]){
                lebar.add(komponen[x]);
            }
        }
        lebar.add(LEBAR_KELENGKAPAN_SMC);
        int[] hasil=new int[lebar.size()];
        for(int x=0;x<hasil.length;x++){
            hasil[x]=lebar.get(x);
        }
        return hasil;
    }

    private void terapkanKolomSmc(){
        tabMode.setColumnIdentifiers(kolomSmc(IDENTITAS_RALAN_SMC,KOMPONEN_RALAN_SMC,komponenRalanAktifSmc));
        aturLebarKolomSmc(tbBangsal,lebarSmc(LEBAR_IDENTITAS_RALAN_SMC,LEBAR_KOMPONEN_RALAN_SMC,komponenRalanAktifSmc));
        tabModeRanapSmc.setColumnIdentifiers(kolomSmc(IDENTITAS_RANAP_SMC,KOMPONEN_RANAP_SMC,komponenRanapAktifSmc));
        aturLebarKolomSmc(tbRanapSmc,lebarSmc(LEBAR_IDENTITAS_RANAP_SMC,LEBAR_KOMPONEN_RANAP_SMC,komponenRanapAktifSmc));
    }

    private boolean[] muatPengaturanSmc(String kelompok,int jumlah){
        boolean[] aktif=new boolean[jumlah];
        Arrays.fill(aktif,true);
        try{
            Preferences pengaturan=Preferences.userRoot().node(NODE_PENGATURAN_SMC);
            for(int x=0;x<jumlah;x++){
                aktif[x]=pengaturan.getBoolean(kelompok+"."+x,true);
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        boolean adaAktif=false;
        for(int x=0;x<jumlah;x++){
            adaAktif=adaAktif||aktif[x];
        }
        if(!adaAktif){
            Arrays.fill(aktif,true);
        }
        return aktif;
    }

    private void simpanPengaturanSmc(String kelompok,boolean[] aktif){
        try{
            Preferences pengaturan=Preferences.userRoot().node(NODE_PENGATURAN_SMC);
            for(int x=0;x<aktif.length;x++){
                pengaturan.putBoolean(kelompok+"."+x,aktif[x]);
            }
            pengaturan.flush();
        }catch(BackingStoreException e){
            System.out.println("Notifikasi : "+e);
        }
    }

    private JPanel panelKelompokSmc(String judul,String[] komponen,boolean[] aktif,widget.CekBox[] pilihan){
        JPanel panel=new JPanel(new GridLayout(0,1,0,2));
        panel.setBackground(new Color(255,255,253));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(240,245,235)),judul,TitledBorder.DEFAULT_JUSTIFICATION,TitledBorder.DEFAULT_POSITION,new Font("Tahoma",0,11),new Color(50,50,50)));
        for(int x=0;x<komponen.length;x++){
            pilihan[x]=new widget.CekBox();
            pilihan[x].setText(komponen[x]);
            pilihan[x].setSelected(aktif[x]);
            pilihan[x].setPreferredSize(new Dimension(180,23));
            panel.add(pilihan[x]);
        }
        return panel;
    }

    private boolean[] ambilPilihanSmc(widget.CekBox[] pilihan){
        boolean[] aktif=new boolean[pilihan.length];
        for(int x=0;x<pilihan.length;x++){
            aktif[x]=pilihan[x].isSelected();
        }
        return aktif;
    }

    private boolean adaYangAktifSmc(boolean[] aktif){
        for(int x=0;x<aktif.length;x++){
            if(aktif[x]){
                return true;
            }
        }
        return false;
    }

    private void aturLebarKolomSmc(JTable tabel,int[] lebar){
        for(int x=0;x<lebar.length;x++){
            tabel.getColumnModel().getColumn(x).setPreferredWidth(lebar[x]);
        }
    }

    private JTable tabelAktifSmc(){
        return TabRMSmc.getSelectedIndex()==0?tbBangsal:tbRanapSmc;
    }

    private void getData() {
        /*
        int row=tbBangsal.getSelectedRow();
        if(row!= -1){
            TKd.setText(tabMode.getValueAt(row,0).toString());
        }
        */
        JTable tabel=tabelAktifSmc();
        int row=tabel.getSelectedRow();
        if(row!= -1){
            TKd.setText(tabel.getValueAt(row,0).toString());
        }
    }

    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,65));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
        }
    }

    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> {
                        if (isDisplayable()) {
                            setCursor(Cursor.getDefaultCursor());
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
        }
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    private static final class WarnaKelengkapanSmc extends WarnaTable {
        private static final long serialVersionUID = 1L;
        private static final Color ADA = new Color(22, 120, 70);
        private static final Color TIDAK_ADA = new Color(200, 30, 30);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            boolean tengah = (value instanceof Integer) || "Ada".equals(value) || "Tidak Ada".equals(value) || "-".equals(value) || (column == table.getColumnCount() - 1);
            setHorizontalAlignment(tengah ? SwingConstants.CENTER : SwingConstants.LEADING);
            if (!isSelected) {
                if ("Ada".equals(value)) {
                    component.setForeground(ADA);
                } else if ("Tidak Ada".equals(value)) {
                    component.setForeground(TIDAK_ADA);
                }
            }
            return component;
        }
    }
}
