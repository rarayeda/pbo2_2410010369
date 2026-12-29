package frame;

import CRUD.configdb;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.FaktorSWOT;

public class frameSWOT extends JFrame {
    private final configdb db = new configdb();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"ID", "Matriks", "Kategori", "Faktor", "Bobot", "Rating", "Skor"}, 0
    );

    private JTextField txtId, txtFaktor, txtBobot, txtRating;
    private JComboBox<String> cmbMatriks, cmbKategori, cmbFilter;
    private JTable tblData;
    private JLabel lblRingkasan;

    public frameSWOT() {
        setTitle("CRUD Matriks IFAS / EFAS - PB02_2410010369");
        setSize(860, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        muatData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Form Faktor SWOT"));

        txtId = new JTextField();
        txtId.setEditable(false);
        cmbMatriks = new JComboBox<>(new String[]{"IFAS", "EFAS"});
        cmbKategori = new JComboBox<>(new String[]{"Kekuatan", "Kelemahan", "Peluang", "Ancaman"});
        txtFaktor = new JTextField();
        txtBobot = new JTextField();
        txtRating = new JTextField();

        form.add(new JLabel("ID:"));
        form.add(txtId);
        form.add(new JLabel("Matriks:"));
        form.add(cmbMatriks);

        form.add(new JLabel("Kategori:"));
        form.add(cmbKategori);
        form.add(new JLabel("Faktor:"));
        form.add(txtFaktor);

        form.add(new JLabel("Bobot:"));
        form.add(txtBobot);
        form.add(new JLabel("Rating:"));
        form.add(txtRating);

        JButton btnSimpan = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        cmbFilter = new JComboBox<>(new String[]{"SEMUA", "IFAS", "EFAS"});

        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAksi.add(btnSimpan);
        panelAksi.add(btnUbah);
        panelAksi.add(btnHapus);
        panelAksi.add(btnBersih);
        panelAksi.add(new JLabel("Filter:"));
        panelAksi.add(cmbFilter);

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(form, BorderLayout.CENTER);
        atas.add(panelAksi, BorderLayout.SOUTH);

        tblData = new JTable(modelTabel);
        JScrollPane scroll = new JScrollPane(tblData);

        lblRingkasan = new JLabel("Skor IFAS: - | Skor EFAS: -");
        lblRingkasan.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));

        add(atas, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(lblRingkasan, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersih.addActionListener(e -> bersihkanForm());
        cmbFilter.addActionListener(e -> muatData());

        tblData.getSelectionModel().addListSelectionListener(e -> {
            int row = tblData.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelTabel.getValueAt(row, 0).toString());
                cmbMatriks.setSelectedItem(modelTabel.getValueAt(row, 1).toString());
                cmbKategori.setSelectedItem(modelTabel.getValueAt(row, 2).toString());
                txtFaktor.setText(modelTabel.getValueAt(row, 3).toString());
                txtBobot.setText(modelTabel.getValueAt(row, 4).toString());
                txtRating.setText(modelTabel.getValueAt(row, 5).toString());
            }
        });
    }

    private FaktorSWOT ambilForm(boolean wajibId) {
        FaktorSWOT f = new FaktorSWOT();
        if (wajibId) {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
                return null;
            }
            f.setId(Integer.parseInt(txtId.getText()));
        }
        f.setMatriks(cmbMatriks.getSelectedItem().toString());
        f.setKategori(cmbKategori.getSelectedItem().toString());
        f.setFaktor(txtFaktor.getText().trim());
        f.setBobot(Double.parseDouble(txtBobot.getText().trim()));
        f.setRating(Double.parseDouble(txtRating.getText().trim()));
        return f;
    }

    private void aksiSimpan() {
        try {
            FaktorSWOT f = ambilForm(false);
            if (f == null) return;
            db.simpanFaktor(f);
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            bersihkanForm();
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage());
        }
    }

    private void aksiUbah() {
        try {
            FaktorSWOT f = ambilForm(true);
            if (f == null) return;
            if (db.ubahFaktor(f)) {
                JOptionPane.showMessageDialog(this, "Data berhasil diubah.");
                bersihkanForm();
                muatData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ubah: " + ex.getMessage());
        }
    }

    private void aksiHapus() {
        try {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
                return;
            }
            int id = Integer.parseInt(txtId.getText());
            if (db.hapusFaktor(id)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                bersihkanForm();
                muatData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtFaktor.setText("");
        txtBobot.setText("");
        txtRating.setText("");
        tblData.clearSelection();
    }

    private void muatData() {
        try {
            modelTabel.setRowCount(0);
            String filter = cmbFilter.getSelectedItem().toString();
            List<FaktorSWOT> list = db.tampilSemua(filter);
            for (FaktorSWOT f : list) {
                modelTabel.addRow(new Object[]{
                    f.getId(), f.getMatriks(), f.getKategori(),
                    f.getFaktor(), f.getBobot(), f.getRating(), f.getSkor()
                });
            }
            double ifas = db.hitungTotalMatriks("IFAS", "Kekuatan", "Kelemahan");
            double efas = db.hitungTotalMatriks("EFAS", "Peluang", "Ancaman");
            String kuadran = (ifas >= 0 && efas >= 0) ? "Kuadran I (Agresif / SO)" : "Evaluasi Ulang";
            lblRingkasan.setText(String.format("Total IFAS: %.2f | Total EFAS: %.2f | Strategi: %s", ifas, efas, kuadran));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
        }
    }
}