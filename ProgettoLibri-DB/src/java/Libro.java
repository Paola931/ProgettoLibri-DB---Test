import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Libro {
    int id;
    String titolo;
    String autore;
    String copertina;
    double mediaVoti;
    String ce;



    public Libro(int id, String titolo, String autore, String copertina, double mediaVoti, String ce) throws SQLException {
        this.id = id;
        this.titolo = titolo;
        this.autore = autore;
        this.copertina = copertina;
        this.mediaVoti = mediaVoti;
        this.ce = ce;
    }


    @Override
    public String toString() {
        return "Libro{" +
                "titolo='" + titolo + '\'' +
                ", autore='" + autore + '\'' +
                ", copertina='" + copertina + '\'' +
                ", mediaVoti=" + getMediaVoti() +
                '}';
    }

    //METODI

    public static double getMediaVoti() {
        ArrayList<Double> votiTotali = new ArrayList<>();

        if (votiTotali.isEmpty()) {
            return 0;
        }
        int somma = 0;
        for (double voto : votiTotali) {
            somma += voto;
        }
        return (double) somma / votiTotali.size();
    }



}
