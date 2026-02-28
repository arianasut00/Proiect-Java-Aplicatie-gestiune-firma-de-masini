package expert.auto.ariana;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clasa MasiniVizual reprezinta fereastra principala a aplicatiei.
 * Aceasta gestioneaza afisarea stocului, filtrarea datelor si actiunile
 * specifice pentru ADMIN (adaugare/stergere) si CLIENT (cumparare/inchiriere).
 */
public class MasiniVizual extends JFrame {
    // Componente GUI legate de fisierul .form
    private JPanel mainPanel;
    private JTable tabelMasini;
    private JScrollPane scrollPane;
    private JTextField txtCautareNume, txtCP, txtBuget, txtKM, txtCombustibil;
    private JButton btnCauta, btnReset, btnCumpara, btnInchiriaza, btnAdauga, btnStergeAdmin, btnInapoi;

    /**
     * Lista care stocheaza toate masinile sub forma de vectori de obiecte
     */
    private static List<Object[]> toateMasinile;
    /**
     * Numele fisierului text unde sunt salvate datele permanent
     */
    private final String FISIER_DATE = "stoc_masini.txt";
    private final String DATE_CONTACT = "Telefon: 0759 000 000\nOrar: Luni - Vineri, 08:00 - 16:00";
    private String rolCurent;

    /**
     * Constructorul ferestrei principale.
     *
     * @param rol Rolul utilizatorului ("ADMIN" sau "CLIENT") primit de la Login.
     */
    public MasiniVizual(String rol) {
        this.rolCurent = rol;
        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Incarcam datele din fisierul text in lista din memorie
        incarcaDateDinFisier();

        boolean esteAdmin = rol.equalsIgnoreCase("ADMIN");
        setTitle(esteAdmin ? "Expert Auto - ADMIN (Gestiune Completa)" : "Expert Auto - Catalog Vanzari");

        // Setam vizibilitatea butoanelor in functie de permisiuni
        if (btnAdauga != null) btnAdauga.setVisible(esteAdmin);
        if (btnStergeAdmin != null) btnStergeAdmin.setVisible(esteAdmin);
        if (btnCumpara != null) btnCumpara.setVisible(!esteAdmin);
        if (btnInchiriaza != null) btnInchiriaza.setVisible(!esteAdmin);

        // Afisam datele initiale in tabel
        actualizeazaTabel();

        /** Logica buton Inapoi: revine la fereastra de Login */
        btnInapoi.addActionListener(e -> {
            new LoginVizual().setVisible(true);
            this.dispose();
        });

        /** Logica de cautare: reincarca tabelul aplicand filtrele scrise */
        btnCauta.addActionListener(e -> actualizeazaTabel());

        /** Logica de resetare: goleste campurile de text si reafiseaza tot stocul */
        btnReset.addActionListener(e -> {
            txtCautareNume.setText("");
            txtCP.setText("");
            txtBuget.setText("");
            txtKM.setText("");
            txtCombustibil.setText("");
            actualizeazaTabel();
        });

        // Actiuni pentru CLIENTI
        btnCumpara.addActionListener(e -> schimbaStatusMasina("VANDUT", "Cerere de cumparare inregistrata!"));
        btnInchiriaza.addActionListener(e -> schimbaStatusMasina("INCHIRIAT", "Cerere de inchiriere confirmata!"));

        // Actiuni pentru ADMIN
        if (btnAdauga != null) btnAdauga.addActionListener(e -> deschideDialogAdaugare());

        if (btnStergeAdmin != null) {
            btnStergeAdmin.addActionListener(e -> {
                int rand = tabelMasini.getSelectedRow();
                if (rand != -1) {
                    // Identificam masina dupa Serie (coloana 0) si o eliminam din lista
                    String serie = tabelMasini.getValueAt(rand, 0).toString();
                    toateMasinile.removeIf(m -> m[0].toString().equals(serie));
                    salveazaDateInFisier();
                    actualizeazaTabel();
                }
            });
        }

        pack();
        setSize(1300, 750);
        setLocationRelativeTo(null);
    }

    /**
     * Reconstruieste modelul tabelului aplicand filtrele de cautare.
     * Ascunde coloanele de date personale (Nume/Prenume) daca utilizatorul este CLIENT.
     */
    private void actualizeazaTabel() {
        boolean esteAdmin = rolCurent.equalsIgnoreCase("ADMIN");
        String[] coloane = esteAdmin ?
                new String[]{"Serie", "Marca", "Model", "Pret", "CP", "KM", "Combustibil", "Status", "Nume Client", "Prenume"} :
                new String[]{"Serie", "Marca", "Model", "Pret", "CP", "KM", "Combustibil", "Status"};

        DefaultTableModel model = new DefaultTableModel(coloane, 0);

        // Preluam textul din filtre si il pregatim pentru comparare
        String fNume = txtCautareNume.getText().toLowerCase();
        String fBuget = txtBuget.getText().trim();
        String fCP = txtCP.getText().trim();
        String fKM = txtKM.getText().trim();
        String fComb = txtCombustibil.getText().toLowerCase();

        for (Object[] r : toateMasinile) {
            String brandModel = (r[1].toString() + " " + r[2].toString()).toLowerCase();
            double pret = (double) r[3];
            int cp = (int) r[4];
            int km = (int) r[5];
            String status = r[7].toString();

            // Verificam daca masina curenta indeplineste toate criteriile de filtrare
            boolean mNume = fNume.isEmpty() || brandModel.contains(fNume);
            boolean mComb = fComb.isEmpty() || r[6].toString().toLowerCase().contains(fComb);

            boolean mBuget = true;
            try {
                if (!fBuget.isEmpty()) mBuget = pret <= Double.parseDouble(fBuget);
            } catch (Exception e) { /* Ignoram formatul gresit */ }

            boolean mCP = true;
            try {
                if (!fCP.isEmpty()) mCP = cp >= Integer.parseInt(fCP);
            } catch (Exception e) { /* Ignoram formatul gresit */ }

            boolean mKM = true;
            try {
                if (!fKM.isEmpty()) mKM = km <= Integer.parseInt(fKM);
            } catch (Exception e) { /* Ignoram formatul gresit */ }

            // Conditie: Adminul vede tot, Clientul vede doar masinile "DISPONIBIL" care trec de filtre
            if ((esteAdmin || status.equals("DISPONIBIL")) && mNume && mBuget && mCP && mKM && mComb) {
                if (esteAdmin) model.addRow(r); // Adminul vede toate cele 10 coloane
                else
                    model.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7]}); // Clientul vede doar 8 coloane
            }
        }
        tabelMasini.setModel(model);
    }

    /**
     * Modifica statusul unei masini selectate si asociaza numele clientului.
     *
     * @param noulStatus Statusul ce va fi setat (ex: VANDUT, INCHIRIAT).
     * @param mesaj      Mesajul de confirmare afisat utilizatorului.
     */
    private void schimbaStatusMasina(String noulStatus, String mesaj) {
        int rand = tabelMasini.getSelectedRow();
        if (rand != -1) {
            String nume = JOptionPane.showInputDialog(this, "Introduceti Nume:");
            String prenume = JOptionPane.showInputDialog(this, "Introduceti Prenume:");

            if (nume != null && prenume != null && !nume.trim().isEmpty()) {
                String serie = tabelMasini.getValueAt(rand, 0).toString();
                for (Object[] m : toateMasinile) {
                    if (m[0].toString().equals(serie)) {
                        m[7] = noulStatus;
                        m[8] = nume;
                        m[9] = prenume;
                        break;
                    }
                }
                salveazaDateInFisier();
                actualizeazaTabel();
                JOptionPane.showMessageDialog(this, mesaj + "\n\nClient: " + nume + " " + prenume + "\n\n" + DATE_CONTACT);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selectati o masina din tabel!");
        }
    }

    /**
     * Citeste datele din stoc_masini.txt si le incarca in lista locala.
     * Datele sunt separate prin virgula in fisier.
     */
    private void incarcaDateDinFisier() {
        toateMasinile = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FISIER_DATE))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] p = linie.split(",");
                if (p.length == 10) {
                    toateMasinile.add(new Object[]{p[0], p[1], p[2], Double.parseDouble(p[3]),
                            Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6], p[7], p[8], p[9]});
                }
            }
        } catch (Exception e) {
            System.out.println("Eroare incarcare fisier. Verificati daca stoc_masini.txt exista.");
        }
    }

    /**
     * Rescrie intregul fisier stoc_masini.txt cu datele actualizate din memorie.
     */
    private void salveazaDateInFisier() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FISIER_DATE))) {
            for (Object[] m : toateMasinile) {
                pw.println(String.join(",", m[0].toString(), m[1].toString(), m[2].toString(),
                        m[3].toString(), m[4].toString(), m[5].toString(), m[6].toString(),
                        m[7].toString(), m[8].toString(), m[9].toString()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Deschide o fereastra secundara (JDialog) pentru adaugarea unei masini noi in stoc.
     * Doar pentru utilizatorii cu rol ADMIN.
     */
    private void deschideDialogAdaugare() {
        JDialog d = new JDialog(this, "Adaugare Masina Noua", true);
        d.setLayout(new GridLayout(8, 2, 5, 5));
        JTextField fS = new JTextField(), fMa = new JTextField(), fMo = new JTextField(),
                fP = new JTextField(), fC = new JTextField(), fK = new JTextField(), fCo = new JTextField();
        JButton bS = new JButton("Salveaza");

        // Adaugam campurile de input in dialog
        d.add(new JLabel(" Serie:"));
        d.add(fS);
        d.add(new JLabel(" Marca:"));
        d.add(fMa);
        d.add(new JLabel(" Model:"));
        d.add(fMo);
        d.add(new JLabel(" Pret:"));
        d.add(fP);
        d.add(new JLabel(" CP:"));
        d.add(fC);
        d.add(new JLabel(" KM:"));
        d.add(fK);
        d.add(new JLabel(" Combustibil:"));
        d.add(fCo);
        d.add(new JLabel(""));
        d.add(bS);

        bS.addActionListener(e -> {
            try {
                // Adaugam obiectul nou in lista si setam statusul initial DISPONIBIL
                toateMasinile.add(new Object[]{fS.getText(), fMa.getText(), fMo.getText(),
                        Double.parseDouble(fP.getText()), Integer.parseInt(fC.getText()),
                        Integer.parseInt(fK.getText()), fCo.getText(), "DISPONIBIL", "-", "-"});
                salveazaDateInFisier();
                actualizeazaTabel();
                d.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Eroare: Verificati formatul numerelor (Pret, CP, KM)!");
            }
        });
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }


    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(0, 0));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(5, 3, new Insets(0, 0, 0, 0), -1, -1));
        mainPanel.add(panel1, BorderLayout.NORTH);
        final JLabel label1 = new JLabel();
        label1.setText("Buget: ");
        panel1.add(label1, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Marca:");
        panel1.add(label2, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnCauta = new JButton();
        btnCauta.setText("Cauta");
        panel1.add(btnCauta, new com.intellij.uiDesigner.core.GridConstraints(1, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtCautareNume = new JTextField();
        panel1.add(txtCautareNume, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        txtBuget = new JTextField();
        panel1.add(txtBuget, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("CP minim:");
        panel1.add(label3, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtCP = new JTextField();
        panel1.add(txtCP, new com.intellij.uiDesigner.core.GridConstraints(2, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("KM");
        panel1.add(label4, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Combustibil");
        panel1.add(label5, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtKM = new JTextField();
        panel1.add(txtKM, new com.intellij.uiDesigner.core.GridConstraints(3, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        txtCombustibil = new JTextField();
        panel1.add(txtCombustibil, new com.intellij.uiDesigner.core.GridConstraints(4, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(6, 1, new Insets(0, 0, 0, 0), -1, -1));
        mainPanel.add(panel2, BorderLayout.SOUTH);
        btnInchiriaza = new JButton();
        btnInchiriaza.setText("Inchiriaza");
        panel2.add(btnInchiriaza, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnCumpara = new JButton();
        btnCumpara.setText("Cumpara");
        panel2.add(btnCumpara, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnReset = new JButton();
        btnReset.setText("Reseteaza filtrele");
        panel2.add(btnReset, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnAdauga = new JButton();
        btnAdauga.setText("Adauga");
        panel2.add(btnAdauga, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnStergeAdmin = new JButton();
        btnStergeAdmin.setText("Sterge");
        panel2.add(btnStergeAdmin, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnInapoi = new JButton();
        btnInapoi.setText("Inapoi la login");
        panel2.add(btnInapoi, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        scrollPane = new JScrollPane();
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        tabelMasini = new JTable();
        scrollPane.setViewportView(tabelMasini);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return mainPanel;
    }
}