import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class UpDownload {

    private BufferedImage foto;

    public UpDownload(BufferedImage foto) {
        this.foto = foto;
    }

    public UpDownload() {
    }

    public boolean caricaFoto(String path) {
        File f = new File(path);
        System.out.println("[DEBUG] Percorso assoluto: " + f.getAbsolutePath());
        System.out.println("[DEBUG] Esiste: " + f.exists() + ", leggibile: " + f.canRead());

        try {
            if (!f.exists() || !f.canRead()) {
                throw new IOException("Il file non esiste o non è leggibile.");
            }

            foto = ImageIO.read(f);
            if (foto == null) {
                throw new IOException("Il file non è un'immagine valida.");
            }

            System.out.println("Foto caricata correttamente!");
            return true;

        } catch (Exception e) {
            System.out.println("Errore nel caricamento della foto: " + e.getMessage());
            return false;
        }
    }

    public String mostraFoto(String path) {
        try {
            BufferedImage foto = ImageIO.read(new File(path));

            JFrame frame = new JFrame("Foto");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // meglio che EXIT_ON_CLOSE
            frame.setSize(foto.getWidth(), foto.getHeight());

            JLabel label = new JLabel(new ImageIcon(foto));
            frame.add(label);
            frame.pack(); // adatta la finestra alle dimensioni dell’immagine
            frame.setVisible(true);

            System.out.println("Foto caricata e mostrata correttamente!");
        } catch (Exception e) {
            System.out.println("Errore nel caricamento della foto: " + e.getMessage());
        }
        return "!";
    }
}
