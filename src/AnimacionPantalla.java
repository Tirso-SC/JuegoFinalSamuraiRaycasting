import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class AnimacionPantalla
{
    private Animacion animacion;

    public AnimacionPantalla(BufferedImage[] frames, int velocidad, boolean repetir)
    {
        animacion = new Animacion(frames, velocidad, repetir);
    }

    public void actualizar()
    {
        animacion.actualizar();
    }

    public void reiniciar()
    {
        animacion.reiniciar();
    }

    public boolean estaTerminada()
    {
        return animacion.estaTerminada();
    }

    public void pintar(Graphics g, int ancho, int alto)
    {
        BufferedImage img = animacion.getFrame();

        if(img != null)
        {
            g.drawImage(img, 0, 0, ancho, alto, null);
        }
    }
}
