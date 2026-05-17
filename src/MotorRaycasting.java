import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MotorRaycasting
{
    PintorTexturas pintorTexturas;
    BufferedImage bufferSuelo;

    public MotorRaycasting()
    {
        pintorTexturas = new PintorTexturas();
    }

    public void pintar(Graphics g, int ancho, int alto, Mapa mapa, Jugador jugador, ArrayList<Enemigo> enemigos, ArrayList<ObjetoRecogible> objetos)
    {
        pintarCielo(g, ancho, alto);
        pintarSueloTexturizado(g, ancho, alto, jugador);

        double[] zBuffer = pintarParedes(g, ancho, alto, mapa, jugador);

        pintarObjetos(g, ancho, alto, jugador, objetos, zBuffer);
        pintarEnemigos(g, ancho, alto, jugador, enemigos, zBuffer);
    }

    void pintarCielo(Graphics g, int ancho, int alto)
    {
        g.setColor(new Color(20, 18, 18));
        g.fillRect(0, 0, ancho, alto / 2);
    }

    void pintarSueloTexturizado(Graphics g, int ancho, int alto, Jugador jugador)
    {
        BufferedImage suelo = pintorTexturas.getSuelo();

        int altoSuelo = alto / 2;

        if(bufferSuelo == null || bufferSuelo.getWidth() != ancho || bufferSuelo.getHeight() != altoSuelo)
        {
            bufferSuelo = new BufferedImage(ancho, altoSuelo, BufferedImage.TYPE_INT_RGB);
        }

        double rayDirX0 = jugador.getDirX() - jugador.getPlanoX();
        double rayDirY0 = jugador.getDirY() - jugador.getPlanoY();

        double rayDirX1 = jugador.getDirX() + jugador.getPlanoX();
        double rayDirY1 = jugador.getDirY() + jugador.getPlanoY();

        for(int y = 0; y < altoSuelo; y++)
        {
            int pantallaY = y + alto / 2;
            int p = pantallaY - alto / 2;

            if(p == 0)
            {
                p = 1;
            }

            double posZ = 0.5 * alto;
            double rowDistance = posZ / p;

            double floorStepX = rowDistance * (rayDirX1 - rayDirX0) / ancho;
            double floorStepY = rowDistance * (rayDirY1 - rayDirY0) / ancho;

            double floorX = jugador.getX() + rowDistance * rayDirX0;
            double floorY = jugador.getY() + rowDistance * rayDirY0;

            for(int x = 0; x < ancho; x++)
            {
                int cellX = (int)Math.floor(floorX);
                int cellY = (int)Math.floor(floorY);

                double parteX = floorX - cellX;
                double parteY = floorY - cellY;

                int texX = (int)(suelo.getWidth() * parteX);
                int texY = (int)(suelo.getHeight() * parteY);

                if(texX < 0) texX = 0;
                if(texY < 0) texY = 0;
                if(texX >= suelo.getWidth()) texX = suelo.getWidth() - 1;
                if(texY >= suelo.getHeight()) texY = suelo.getHeight() - 1;

                int color = suelo.getRGB(texX, texY);
                color = 0xFF000000 | (color & 0x00FFFFFF);

                bufferSuelo.setRGB(x, y, color);

                floorX = floorX + floorStepX;
                floorY = floorY + floorStepY;
            }
        }

        g.drawImage(bufferSuelo, 0, alto / 2, null);
    }

    double[] pintarParedes(Graphics g, int ancho, int alto, Mapa mapa, Jugador jugador)
    {
        double[] zBuffer = new double[ancho];
        int anchoColumna = 2;

        for(int x = 0; x < ancho; x = x + anchoColumna)
        {
            double camaraX = 2 * x / (double)ancho - 1;

            double rayoDirX = jugador.getDirX() + jugador.getPlanoX() * camaraX;
            double rayoDirY = jugador.getDirY() + jugador.getPlanoY() * camaraX;

            int mapaX = (int)jugador.getX();
            int mapaY = (int)jugador.getY();

            double deltaDistX;
            double deltaDistY;

            if(rayoDirX == 0) deltaDistX = 1000000;
            else deltaDistX = Math.abs(1 / rayoDirX);

            if(rayoDirY == 0) deltaDistY = 1000000;
            else deltaDistY = Math.abs(1 / rayoDirY);

            double ladoDistX;
            double ladoDistY;
            int pasoX;
            int pasoY;

            if(rayoDirX < 0)
            {
                pasoX = -1;
                ladoDistX = (jugador.getX() - mapaX) * deltaDistX;
            }
            else
            {
                pasoX = 1;
                ladoDistX = (mapaX + 1.0 - jugador.getX()) * deltaDistX;
            }

            if(rayoDirY < 0)
            {
                pasoY = -1;
                ladoDistY = (jugador.getY() - mapaY) * deltaDistY;
            }
            else
            {
                pasoY = 1;
                ladoDistY = (mapaY + 1.0 - jugador.getY()) * deltaDistY;
            }

            int lado = 0;
            int tipoPared = 1;
            boolean choca = false;

            while(!choca)
            {
                if(ladoDistX < ladoDistY)
                {
                    ladoDistX += deltaDistX;
                    mapaX += pasoX;
                    lado = 0;
                }
                else
                {
                    ladoDistY += deltaDistY;
                    mapaY += pasoY;
                    lado = 1;
                }

                if(mapa.esPared(mapaX, mapaY))
                {
                    choca = true;
                    tipoPared = mapa.getValor(mapaX, mapaY);
                }
            }

            double distancia;

            if(lado == 0) distancia = ladoDistX - deltaDistX;
            else distancia = ladoDistY - deltaDistY;

            if(distancia < 0.05)
            {
                distancia = 0.05;
            }

            int altoPared = (int)(alto / distancia);
            int inicioReal = -altoPared / 2 + alto / 2;
            int finReal = altoPared / 2 + alto / 2;

            int inicio = inicioReal;
            int fin = finReal;

            if(inicio < 0) inicio = 0;
            if(fin >= alto) fin = alto - 1;

            double wallX;

            if(lado == 0)
            {
                wallX = jugador.getY() + distancia * rayoDirY;
            }
            else
            {
                wallX = jugador.getX() + distancia * rayoDirX;
            }

            wallX = wallX - Math.floor(wallX);

            pintorTexturas.pintarColumna(g, x, anchoColumna, inicio, fin, inicioReal, altoPared, tipoPared, wallX, lado, rayoDirX, rayoDirY);

            for(int i = 0; i < anchoColumna; i++)
            {
                if(x + i >= 0 && x + i < ancho)
                {
                    zBuffer[x + i] = distancia;
                }
            }
        }

        return zBuffer;
    }

    void pintarObjetos(Graphics g, int ancho, int alto, Jugador jugador, ArrayList<ObjetoRecogible> objetos, double[] zBuffer)
    {
        for(int i = 0; i < objetos.size(); i++)
        {
            ObjetoRecogible o = objetos.get(i);

            if(!o.isRecogido())
            {
                pintarSprite(g, ancho, alto, jugador, o.getX(), o.getY(), o.getImagen(), zBuffer, null, o.getEscala());
            }
        }
    }

    void pintarEnemigos(Graphics g, int ancho, int alto, Jugador jugador, ArrayList<Enemigo> enemigos, double[] zBuffer)
    {
        ArrayList<Enemigo> copia = new ArrayList<Enemigo>();

        for(int i = 0; i < enemigos.size(); i++)
        {
            copia.add(enemigos.get(i));
        }

        Collections.sort(copia, new Comparator<Enemigo>()
        {
            @Override
            public int compare(Enemigo e1, Enemigo e2)
            {
                double d1 = distanciaCuadrada(jugador, e1);
                double d2 = distanciaCuadrada(jugador, e2);

                if(d1 < d2) return 1;
                if(d1 > d2) return -1;
                return 0;
            }
        });

        for(int i = 0; i < copia.size(); i++)
        {
            Enemigo e = copia.get(i);

            if(e.isActivo())
            {
                pintarSprite(g, ancho, alto, jugador, e.getX(), e.getY(), e.getImagen(), zBuffer, e, e.getEscalaSprite());
            }
        }
    }

    static double distanciaCuadrada(Jugador jugador, Enemigo enemigo)
    {
        double dx = jugador.getX() - enemigo.getX();
        double dy = jugador.getY() - enemigo.getY();
        return dx * dx + dy * dy;
    }

    void pintarSprite(Graphics g, int ancho, int alto, Jugador jugador, double spriteMundoX, double spriteMundoY, BufferedImage imagen, double[] zBuffer, Enemigo enemigo, double escalaExtra)
    {
        if(imagen == null)
        {
            return;
        }

        if(enemigo != null)
        {
            enemigo.setVisibleEnPantalla(false);
        }

        double spriteX = spriteMundoX - jugador.getX();
        double spriteY = spriteMundoY - jugador.getY();

        double invDet = 1.0 / (jugador.getPlanoX() * jugador.getDirY() - jugador.getDirX() * jugador.getPlanoY());

        double transformX = invDet * (jugador.getDirY() * spriteX - jugador.getDirX() * spriteY);
        double transformY = invDet * (-jugador.getPlanoY() * spriteX + jugador.getPlanoX() * spriteY);

        if(transformY <= 0.20)
        {
            return;
        }

        // Solo oculto enemigos MUY lejos.
        if(enemigo != null && transformY > 18.0)
        {
            return;
        }

        int spriteScreenX = (int)((ancho / 2) * (1 + transformX / transformY));

        int altoSprite = Math.abs((int)(alto / transformY * escalaExtra));

        // Si son demasiado pequeños, no los dibujo.
        if(enemigo != null && enemigo.getTipo().equals("Zombie") && altoSprite < 55)
        {
            return;
        }

        if(enemigo != null && enemigo.getTipo().equals("Oni") && altoSprite < 110)
        {
            return;
        }

        if(altoSprite > alto * 2)
        {
            altoSprite = alto * 2;
        }

        int anchoSprite = altoSprite * imagen.getWidth() / imagen.getHeight();

        int offsetY = 0;

        if(enemigo != null && enemigo.getTipo().equals("Zombie"))
        {
            offsetY = 35;
        }

        if(enemigo != null && enemigo.getTipo().equals("Oni"))
        {
            offsetY = 15;
        }

        int inicioY = -altoSprite / 2 + alto / 2 + offsetY;
        int finY = altoSprite / 2 + alto / 2 + offsetY;

        if(inicioY < 0) inicioY = 0;
        if(finY >= alto) finY = alto - 1;

        int inicioX = -anchoSprite / 2 + spriteScreenX;
        int finX = anchoSprite / 2 + spriteScreenX;

        if(enemigo != null)
        {
            enemigo.setRectPantalla(new Rectangle(inicioX, inicioY, anchoSprite, finY - inicioY));
            enemigo.setDistanciaPantalla(transformY);
        }

        boolean pintado = false;
        int anchoColumna = 2;

        for(int stripe = inicioX; stripe < finX; stripe = stripe + anchoColumna)
        {
            if(stripe >= 0 && stripe < ancho)
            {
                if(transformY < zBuffer[stripe])
                {
                    int texX = (stripe - inicioX) * imagen.getWidth() / anchoSprite;

                    if(texX < 0) texX = 0;
                    if(texX >= imagen.getWidth()) texX = imagen.getWidth() - 1;

                    g.drawImage(imagen, stripe, inicioY, stripe + anchoColumna, finY, texX, 0, texX + 1, imagen.getHeight(), null);
                    pintado = true;
                }
            }
        }

        if(enemigo != null)
        {
            enemigo.setVisibleEnPantalla(pintado);
        }
    }
}
