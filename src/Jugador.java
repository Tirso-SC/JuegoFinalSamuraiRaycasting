import java.awt.Rectangle;
import java.util.ArrayList;

public class Jugador extends Entidad
{
    private double dirX;
    private double dirY;
    private double planoX;
    private double planoY;

    private int vida;
    private int vidaMaxima;
    private int tiempoRojo;

    public Jugador(double x, double y)
    {
        super(x, y);

        dirX = 1;
        dirY = 0;

        planoX = 0;
        planoY = 0.66;

        vidaMaxima = 100;
        vida = vidaMaxima;
        tiempoRojo = 0;
    }

    public void actualizar()
    {
        if(tiempoRojo > 0)
        {
            tiempoRojo--;
        }
    }

    public void mover(double cantidad, Mapa mapa, ArrayList<Enemigo> enemigos)
    {
        double margen = 0.23;

        double nuevoX = x + dirX * cantidad;
        double nuevoY = y + dirY * cantidad;

        if(mapa.esLibreConMargen(nuevoX, y, margen) && !chocaConEnemigo(nuevoX, y, enemigos))
        {
            x = nuevoX;
        }

        if(mapa.esLibreConMargen(x, nuevoY, margen) && !chocaConEnemigo(x, nuevoY, enemigos))
        {
            y = nuevoY;
        }
    }

    boolean chocaConEnemigo(double nuevoX, double nuevoY, ArrayList<Enemigo> enemigos)
    {
        Rectangle futuro = new Rectangle((int)(nuevoX * 100) - 26, (int)(nuevoY * 100) - 26, 52, 52);

        for(int i = 0; i < enemigos.size(); i++)
        {
            Enemigo e = enemigos.get(i);

            if(e.estaVivo() && e.isActivo() && futuro.intersects(e.getRectangulo()))
            {
                return true;
            }
        }

        return false;
    }

    public void girar(double angulo)
    {
        double viejoDirX = dirX;

        dirX = dirX * Math.cos(angulo) - dirY * Math.sin(angulo);
        dirY = viejoDirX * Math.sin(angulo) + dirY * Math.cos(angulo);

        double viejoPlanoX = planoX;

        planoX = planoX * Math.cos(angulo) - planoY * Math.sin(angulo);
        planoY = viejoPlanoX * Math.sin(angulo) + planoY * Math.cos(angulo);
    }

    public void recibirDanyo(int danyo)
    {
        vida = vida - danyo;
        tiempoRojo = 14;

        if(vida < 0)
        {
            vida = 0;
        }
    }

    public void curar(int cantidad)
    {
        vida = vida + cantidad;

        if(vida > vidaMaxima)
        {
            vida = vidaMaxima;
        }
    }

    public boolean estaMuerto()
    {
        return vida <= 0;
    }

    public int getVida()
    {
        return vida;
    }

    public int getVidaMaxima()
    {
        return vidaMaxima;
    }

    public int getTiempoRojo()
    {
        return tiempoRojo;
    }

    public double getDirX()
    {
        return dirX;
    }

    public double getDirY()
    {
        return dirY;
    }

    public double getPlanoX()
    {
        return planoX;
    }

    public double getPlanoY()
    {
        return planoY;
    }
}
