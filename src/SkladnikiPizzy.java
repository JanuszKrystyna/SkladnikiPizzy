//UPDATE 1

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SkladnikiPizzy extends JFrame {

    // Lista przechowująca pola wyboru składników pizzy
    private final List<JCheckBox> skladniki = new ArrayList<>();
    // Pole tekstowe na imię klienta składającego zamówienie
    private final JTextField poleImie = new JTextField(20);
    // Etykieta podsumowująca szczegóły zamówienia
    private final JLabel etykietaPodsumowania = new JLabel(" ");
    // Przycisk umożliwiający zatwierdzenie i złożenie zamówienia
    private final JButton przyciskZamowienia = new JButton("Złóż zamówienie");
    // Przycisk wczytujący ostatnio zapisane zamówienie z pliku
    private final JButton przyciskWczytaj = new JButton("Wczytaj ostatnie");
    // Nazwa pliku tekstowego przechowującego dane zamówienia
    private static final String NAZWA_PLIKU = "zamowienie.txt";

    public SkladnikiPizzy() {
        setTitle("Zamówienie pizzy");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 380);
        setLocationRelativeTo(null);

        String[] dostepneSkladniki = {
                "Ser mozzarella", "Pieczarki", "Salami", "Oliwki",
                "Papryka", "Cebula", "Szpinak", "Kukurydza"
        };

        JPanel panelGlowny = new JPanel();
        panelGlowny.setLayout(new BoxLayout(panelGlowny, BoxLayout.Y_AXIS));
        panelGlowny.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panelGlowny.add(new JLabel("Imię klienta:"));
        panelGlowny.add(poleImie);
        panelGlowny.add(Box.createVerticalStrut(10));
        panelGlowny.add(new JLabel("Wybierz składniki:"));

        // Dynamiczne dodawanie pól wyboru do interfejsu i listy obiektów
        for (String skladnik : dostepneSkladniki) {
            JCheckBox poleWyboru = new JCheckBox(skladnik);
            skladniki.add(poleWyboru);
            panelGlowny.add(poleWyboru);
        }

        panelGlowny.add(Box.createVerticalStrut(10));
        panelGlowny.add(etykietaPodsumowania);

        JPanel panelPrzyciskow = new JPanel(new FlowLayout());
        panelPrzyciskow.add(przyciskZamowienia);
        panelPrzyciskow.add(przyciskWczytaj);
        panelGlowny.add(panelPrzyciskow);

        // Umieszczenie głównego panelu w przewijanym kontenerze na wypadek długiej listy
        add(new JScrollPane(panelGlowny));

        przyciskZamowienia.addActionListener(e -> zapiszZamowienie());
        przyciskWczytaj.addActionListener(e -> wczytajZamowienie());
    }

    // Pomocnicza metoda filtrująca i zwracająca listę nazw tylko zaznaczonych składników
    private List<String> pobierzZaznaczoneSkladniki() {
        List<String> zaznaczone = new ArrayList<>();
        for (JCheckBox poleWyboru : skladniki) {
            if (poleWyboru.isSelected()) {
                zaznaczone.add(poleWyboru.getText());
            }
        }
        return zaznaczone;
    }

    // Zapisuje dane zamówienia (imię i zaznaczone składniki) do pliku tekstowego
    private void zapiszZamowienie() {
        String imie = poleImie.getText().trim();
        if (imie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj imię klienta!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        List<String> zaznaczone = pobierzZaznaczoneSkladniki();
        if (zaznaczone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wybierz co najmniej jeden składnik!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        etykietaPodsumowania.setText("<html>Zamówienie: " + String.join(", ", zaznaczone) + "</html>");

        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(NAZWA_PLIKU))) {
            zapisywacz.write(imie);
            zapisywacz.newLine();
            for (String skladnik : zaznaczone) {
                zapisywacz.write(skladnik);
                zapisywacz.newLine();
            }
            JOptionPane.showMessageDialog(this, "Zamówienie zapisane!");
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Wczytuje dane ostatniego zamówienia z pliku i odpowiednio ustawia pola w formularzu
    private void wczytajZamowienie() {
        for (JCheckBox poleWyboru : skladniki) {
            poleWyboru.setSelected(false);
        }

        try (BufferedReader czytnik = new BufferedReader(new FileReader(NAZWA_PLIKU))) {
            String imie = czytnik.readLine();
            if (imie != null) {
                poleImie.setText(imie);
            }
            List<String> wczytane = new ArrayList<>();
            String linia;
            while ((linia = czytnik.readLine()) != null) {
                wczytane.add(linia);
                for (JCheckBox poleWyboru : skladniki) {
                    if (poleWyboru.getText().equals(linia)) {
                        poleWyboru.setSelected(true);
                    }
                }
            }
            etykietaPodsumowania.setText("<html>Wczytano: " + String.join(", ", wczytane) + "</html>");
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Brak zapisanego zamówienia.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Standardowe utworzenie i pokazanie okna konfiguratora zamówienia pizzy
        SkladnikiPizzy przyklad = new SkladnikiPizzy();
        przyklad.setVisible(true);
    }
}