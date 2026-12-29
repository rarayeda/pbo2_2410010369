package frame;

import CRUD.configdb;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class frameUtama extends JFrame {
    public frameUtama() {
        setTitle("Menu Utama - PB02_2410010369");
        setSize(480, 240);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        configdb db = new configdb();
        String infoResp = "Responden: -";
        try {
            infoResp = "Total Responden (3 Kecamatan): " + db.totalResponden();
        } catch (SQLException ignored) {}

        JLabel lblJudul = new JLabel("Sistem Analisis SWOT Sapi Potong", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblResp = new JLabel(infoResp, SwingConstants.CENTER);

        JButton btnBukaCRUD = new JButton("Buka CRUD Matriks IFAS / EFAS");
        btnBukaCRUD.addActionListener(e -> new frameSWOT().setVisible(true));

        setLayout(new GridLayout(3, 1, 10, 10));
        add(lblJudul);
        add(lblResp);

        JPanel p = new JPanel();
        p.add(btnBukaCRUD);
        add(p);
    }
}