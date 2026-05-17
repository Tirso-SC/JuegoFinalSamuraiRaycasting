public class Mapa
{
    /*
     * 0 = suelo
     * 1, 2, 3 = paredes normales
     * 9 = puerta que se abre al acercarte
     */
    private int[][] datos =
    {
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,2,0,0,0,0,0,0,9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,2,1,1,3,1,1,0,0,0,2,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,2,0,0,0,1,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,2,1,1,1,1,1,1,1,0,0,1,1,1,0,0,0,0,0,1,1,3,1,3,1,1,3,1,1,1},
        {1,0,0,0,0,0,0,0,0,2,0,0,0,2,0,0,0,0,0,0,1,0,0,1,0,1,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0,1,0,0,1,0,1,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,1,0,1,1,1,1,0,0,0,1,1,1,2,1,2,1,1,0,0,1,1,1,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,9,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,9,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,0,0,0,0,0,0,0,9,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,0,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    public int getValor(int x, int y)
    {
        if(x < 0 || x >= getColumnas() || y < 0 || y >= getFilas())
        {
            return 1;
        }

        return datos[y][x];
    }

    public boolean esLibre(double x, double y)
    {
        return getValor((int)x, (int)y) == 0;
    }

    public boolean esLibreConMargen(double x, double y, double margen)
    {
        if(!esLibre(x - margen, y - margen)) return false;
        if(!esLibre(x + margen, y - margen)) return false;
        if(!esLibre(x - margen, y + margen)) return false;
        if(!esLibre(x + margen, y + margen)) return false;

        return true;
    }

    public boolean esPared(int x, int y)
    {
        return getValor(x, y) > 0;
    }

    public boolean hayParedEntre(double x1, double y1, double x2, double y2)
    {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double distancia = Math.sqrt(dx * dx + dy * dy);

        int pasos = (int)(distancia * 12);

        if(pasos < 1)
        {
            pasos = 1;
        }

        for(int i = 0; i < pasos; i++)
        {
            double t = i / (double)pasos;
            double x = x1 + dx * t;
            double y = y1 + dy * t;

            if(esPared((int)x, (int)y))
            {
                return true;
            }
        }

        return false;
    }

    public void abrirPuertasCerca(Jugador jugador)
    {
        int jx = (int)jugador.getX();
        int jy = (int)jugador.getY();

        for(int y = jy - 1; y <= jy + 1; y++)
        {
            for(int x = jx - 1; x <= jx + 1; x++)
            {
                if(x >= 0 && x < getColumnas() && y >= 0 && y < getFilas())
                {
                    if(datos[y][x] == 9)
                    {
                        datos[y][x] = 0;
                    }
                }
            }
        }
    }

    public int getFilas()
    {
        return datos.length;
    }

    public int getColumnas()
    {
        return datos[0].length;
    }
}
