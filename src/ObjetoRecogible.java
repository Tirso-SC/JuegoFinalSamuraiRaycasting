import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class ObjetoRecogible extends Entidad
{
    private String tipo;
    private BufferedImage imagen;
    private boolean recogido;
    private double escala;

    public ObjetoRecogible(double x, double y, String tipo, BufferedImage imagen, double escala)
    {
        super(x, y);
        this.tipo = tipo;
        this.imagen = imagen;
        this.escala = escala;
        recogido = false;
    }

    public String getTipo()
    {
        return tipo;
    }

    public BufferedImage getImagen()
    {
        return imagen;
    }

    public double getEscala()
    {
        return escala;
    }

    public boolean isRecogido()
    {
        return recogido;
    }

    public void setRecogido(boolean recogido)
    {
        this.recogido = recogido;
    }

    @Override
    public Rectangle getRectangulo()
    {
        return new Rectangle((int)(x * 100) - 35, (int)(y * 100) - 35, 70, 70);
    }
}
