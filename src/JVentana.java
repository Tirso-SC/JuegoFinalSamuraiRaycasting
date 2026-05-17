import java.awt.BorderLayout;
import javax.swing.JFrame;

public class JVentana extends JFrame
{
    PanelJuego panelJuego;

    public static void main(String[] args)
    {
        new JVentana();
    }

    public JVentana()
    {
        super("Katana Oni");

        panelJuego = new PanelJuego();
        this.add(panelJuego, BorderLayout.CENTER);

        this.setSize(1000, 700);
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);

        panelJuego.requestFocusInWindow();
    }
}
