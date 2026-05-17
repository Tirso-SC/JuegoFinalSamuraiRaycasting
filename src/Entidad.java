import java.awt.Rectangle;

public class Entidad
{
    protected double x;
    protected double y;

    public Entidad(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    public double getX()
    {
        return x;
    }

    public double getY()
    {
        return y;
    }

    public Rectangle getRectangulo()
    {
        return new Rectangle((int)(x * 100) - 30, (int)(y * 100) - 30, 60, 60);
    }
}
