import java.sql.*;
import java.util.ArrayList;

public class Lettore extends Utente {

   Connection c;


    public Lettore(int id, String nomeUtente, String email, String password, TipoUtenza tipoUtenza, String immagineProfilo,Connection connection) throws SQLException{
        super(id, email, password, nomeUtente, immagineProfilo, tipoUtenza,connection);
    }

    public Lettore(Connection connection) throws SQLException {
        super(connection);
        this.c = connection;
    }

    public String getNomeUtente() {
        return nomeUtente;
    }

    public void setNomeUtente(String nomeUtente) {
        this.nomeUtente = nomeUtente;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Lettore{" +
                "tipoUtenza=" + tipoUtenza +
                ", immagineProfilo='" + immagineProfilo + '\'' +
                ", nomeUtente='" + nomeUtente + '\'' +
                ", password='" + password + '\'' +
                ", email='" + email + '\'' +
                ", id=" + id +
                '}';
    }


    //METODI

    private boolean checkVoto(int voto) {
        if (!(voto > 1) || !(voto <= 5)) {
            System.out.println("Il voto deve essere tra 1 e 5");
            return false;
        } else {
            System.out.println("Grazie per aver votato!");
            return true;
        }
    }

    int voto;

    public void aggiungiLibriLetti(Utente utenteloggato) throws SQLException {
        try (Statement s = utenteloggato.getConn().createStatement()) {

            int idLibro = utenteloggato.cercaLibro();

            if(idLibro == -1){
                System.out.println("Impossibile aggiungere libro ai libri letti perché non esiste.");
                return;
            }
            if(checkLibriLetti(idLibro)) {
                System.out.println("Prima di continuare: ");
               do {
                   System.out.println("Dai un voto a questo libro da 1 a 5");
                   voto = Input.scr.nextInt();
                   Input.scr.nextLine();
               }while(!checkVoto(voto));

                    String q = "INSERT INTO " + "libriletti" + " (id_utentell, id_libroll, voto) " +
                            "VALUES (" + utenteloggato.getId() + ", '" + idLibro + "', '" + voto + "')";
                    s.executeUpdate(q);
                    System.out.println("Libro aggiunto ai libri letti");

                    double media = Libro.getMediaVoti();
                    String q2 = "UPDATE " + "libro" + " SET media_voti = '" + media + "' WHERE id_libro = '" + idLibro + "'";
                    s.executeUpdate(q2);

            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void aggiungiListaDesideri(Utente utenteloggato) throws SQLException {

        try (Statement s = utenteloggato.getConn().createStatement()) {

            int idLibro = utenteloggato.cercaLibro();

            if(idLibro == -1){
                System.out.println("Impossibile aggiungere libro alla lista desideri perché non esiste.");
                return;
            }

            if (checkListaDesideri(idLibro)) {
                String q = "INSERT INTO "+ "listadesideri" +" (id_utenteld, id_librold) " +
                        "VALUES ( " + utenteloggato.getId() + " ,'" + idLibro + "')";
                s.executeUpdate(q);
                System.out.println("Libro aggiunto alla lista desideri!");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    private boolean checkLibriLetti(int idLibro) throws SQLException {
        try (Statement s = c.createStatement()) {

            String q = "SELECT EXISTS (SELECT * FROM "+ "libriletti" +"  WHERE id_libroll = '" + idLibro + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);

            if (rs.next()) {

                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Libro già presente nella tua lista dei libri letti");
                    return false;
                } else {
                    return true;
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    private boolean checkListaDesideri(int idLibro) throws SQLException {
        try (Statement s = c.createStatement()) {


            String q = "SELECT EXISTS (SELECT * FROM "+ "listadesideri" +"  WHERE id_librold = '" + idLibro + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);

            if (rs.next()) {

                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Libro già presente nella tua lista desideri");
                    return false;
                } else {
                    return true;
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public ArrayList<String> visioneLibriLetti(Utente utenteloggato) throws Exception {
        ArrayList<String> libriLetti = new ArrayList<>();
        try (Statement s = utenteloggato.getConn().createStatement()) {

            String q = "SELECT l.id_libro, l.titolo, l.autore, l.media_voti, l.ce FROM "+ "libro" +"  AS l " +
                    "JOIN "+ "libriletti" +" AS ll on ll.id_libroll = l.id_libro WHERE ll.id_utentell = " + utenteloggato.getId() + "";
            ResultSet rs = s.executeQuery(q);
            while (rs.next()) {
                System.out.println("Libri Letti dall'utente " + utenteloggato.getNomeUtente() + ":");
                String libro = "idLibro: " + rs.getInt("id_libro") + " - " +
                        "Titolo: " + rs.getString("titolo") + " - " +
                        "Autore: " + rs.getString("autore") + " - " +
                        "Media voti: " + rs.getDouble("media_voti") + " - " +
                        "Casa Editrice: " + rs.getString("ce");
                libriLetti.add(libro);
                System.out.println(libro);
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        if (!libriLetti.isEmpty()) {
            return libriLetti;
        } else {
            System.out.println( "Non sono presenti libri nella lista dei libri letti");
            return libriLetti;
        }
    }

    public ArrayList<String> visioneListaDesideri(Utente utenteloggato) throws Exception {
        ArrayList<String> listaDesideri = new ArrayList<>();
        try ( Statement s = c.createStatement()) {


            String q = "SELECT l.id_libro, l.titolo, l.autore, l.media_voti, l.ce FROM "+ "libro" +"  AS l " +
                    "JOIN "+ "listadesideri" +" AS ld on ld.id_librold = l.id_libro WHERE ld.id_utenteld = " + utenteloggato.getId() + "";
            ResultSet rs = s.executeQuery(q);

            while (rs.next()) {
                System.out.println("Lista Desideri dell'utente " + utenteloggato.getNomeUtente() + ":");
                String libro = "idLibro: " + rs.getInt("id_libro") + " - " +
                        "Titolo: " + rs.getString("titolo") + " - " +
                        "Autore: " + rs.getString("autore") + " - " +
                        "Media voti: " + rs.getDouble("media_voti") + " - " +
                        "Casa Editrice: " + rs.getString("ce");
                listaDesideri.add(libro);
                System.out.println(libro);
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        if (listaDesideri.isEmpty()) {
            System.out.println("Non sono presenti libri nella lista desideri");
            return listaDesideri;
        } else {
            return listaDesideri;
        }
    }
}

