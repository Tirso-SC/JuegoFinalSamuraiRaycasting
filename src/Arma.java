import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Arma
{
    protected String nombre;
    protected int danyo;
    protected double alcanceMaximo;
    protected Animacion quieta;
    protected Animacion ataque;
    protected boolean atacando;

    public Arma(String nombre, int danyo, double alcanceMaximo, Animacion quieta, Animacion ataque)
    {
        this.nombre = nombre;
        this.danyo = danyo;
        this.alcanceMaximo = alcanceMaximo;
        this.quieta = quieta;
        this.ataque = ataque;
        atacando = false;
    }

    public void actualizar()
    {
        if(atacando)
        {
            ataque.actualizar();

            if(ataque.estaTerminada())
            {
                atacando = false;
            }
        }
        else
        {
            quieta.actualizar();
        }
    }

    public boolean atacar()
    {
        if(atacando)
        {
            return false;
        }

        atacando = true;
        ataque.reiniciar();
        return true;
    }

    public void pintar(Graphics g, int ancho, int alto)
    {
        BufferedImage img;

        if(atacando)
        {
            img = ataque.getFrame();
        }
        else
        {
            img = quieta.getFrame();
        }

        if(img == null)
        {
            return;
        }

        double escalaX = ancho / (double)img.getWidth();
        double escalaY = alto / (double)img.getHeight();
        double escalaFinal = Math.min(escalaX, escalaY);

        int w = (int)(img.getWidth() * escalaFinal);
        int h = (int)(img.getHeight() * escalaFinal);

        int x = ancho - w;
        int y = alto - h;

        g.drawImage(img, x, y, w, h, null);
    }

    public int getDanyo()
    {
        return danyo;
    }

    public double getAlcanceMaximo()
    {
        return alcanceMaximo;
    }

    public String getNombre()
    {
        return nombre;
    }
}
