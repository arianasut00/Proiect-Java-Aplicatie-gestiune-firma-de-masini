package expert.auto.ariana;

import javax.swing.*;

/**
 * Clasa Main reprezinta punctul de lansare al intregii aplicatii Expert Auto.
 * Aceasta are rolul de a initializa contextul grafic si de a afisa prima fereastra.
 */
public class Main {

    /**
     * Metoda principala de executie.
     * @param args Argumente primite din linia de comanda (nu sunt folosite in acest proiect).
     */
    public static void main(String[] args) {

        /**
         * SwingUtilities.invokeLater este folosita pentru a asigura ca interfata
         * grafica este creata si modificata pe firul de executie corect (Event Dispatch Thread).
         * Acest lucru previne blocarea ferestrelor sau erorile de afisare.
         */
        SwingUtilities.invokeLater(() -> {

            // Cream instanta ferestrei de Login.
            // Nu pornim direct MasiniVizual deoarece aplicatia necesita autentificare.
            LoginVizual login = new LoginVizual();

            // Facem fereastra vizibila pentru utilizator.
            login.setVisible(true);

            // Din acest punct, logica aplicatiei este preluata de LoginVizual.
        });
    }
}