import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;

public class MiniMapa
{
    int tamanyo = 4;

    public void pintar(Graphics g, int inicioX, int inicioY, Mapa mapa, Jugador jugador, ArrayList<Enemigo> enemigos)
    {
        for(int y = 0; y < mapa.getFilas(); y++)
        {
            for(int x = 0; x < mapa.getColumnas(); x++)
            {
                int valor = mapa.getValor(x, y);

                if(valor == 0)
                {
                    g.setColor(Color.BLACK);
                }
                else if(valor == 9)
                {
                    g.setColor(Color.ORANGE);
                }
                else
                {
                    g.setColor(Color.WHITE);
                }

                g.fillRect(inicioX + x * tamanyo, inicioY + y * tamanyo, tamanyo, tamanyo);
            }
        }

        for(int i = 0; i < enemigos.size(); i++)
        {
            Enemigo e = enemigos.get(i);

            if(e.estaVivo() && e.isActivo())
            {
                if(e.getTipo().equals("Oni"))
                {
                    g.setColor(Color.RED);
                }
                else
                {
                    g.setColor(Color.YELLOW);
                }

                g.fillOval(inicioX + (int)(e.getX() * tamanyo) - 2, inicioY + (int)(e.getY() * tamanyo) - 2, 4, 4);
            }
        }

        int px = inicioX + (int)(jugador.getX() * tamanyo);
        int py = inicioY + (int)(jugador.getY() * tamanyo);

        g.setColor(Color.GREEN);
        g.fillOval(px - 3, py - 3, 6, 6);
        g.drawLine(px, py, px + (int)(jugador.getDirX() * 10), py + (int)(jugador.getDirY() * 10));
    }
}
