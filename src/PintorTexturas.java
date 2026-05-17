import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;

import javax.imageio.ImageIO;

public class PintorTexturas
{
    BufferedImage[] paredes;
    BufferedImage suelo;
    BufferedImage puerta;

    public PintorTexturas()
    {
        cargarTexturas();
    }

    void cargarTexturas()
    {
        ArrayList<BufferedImage> listaParedes = new ArrayList<BufferedImage>();

        String[] carpetas =
        {
            "assets/texturas",
            "src/assets/texturas",
            "../assets/texturas",
            "../src/assets/texturas"
        };

        for(int c = 0; c < carpetas.length; c++)
        {
            File dir = new File(carpetas[c]);

            if(dir.exists() && dir.isDirectory())
            {
                File[] archivos = dir.listFiles();

                if(archivos != null)
                {
                    Arrays.sort(archivos);

                    for(int i = 0; i < archivos.length; i++)
                    {
                        String nombre = archivos[i].getName().toLowerCase();

                        if(nombre.endsWith(".png") || nombre.endsWith(".jpg") || nombre.endsWith(".jpeg"))
                        {
                            try
                            {
                                BufferedImage img = ImageIO.read(archivos[i]);

                                if(img != null)
                                {
                                    img = CargadorImagenes.hacerOpaca(img);

                                    if(nombre.contains("suelo"))
                                    {
                                        suelo = img;
                                    }
                                    else if(nombre.contains("puerta"))
                                    {
                                        puerta = img;
                                    }
                                    else
                                    {
                                        listaParedes.add(img);
                                    }
                                }
                            }
                            catch(Exception e)
                            {
                                System.out.println("Error cargando textura: " + archivos[i].getPath());
                            }
                        }
                    }
                }
            }
        }

        if(listaParedes.size() == 0)
        {
            listaParedes.add(CargadorImagenes.crearPlaceholder(128, 128, Color.GRAY));
        }

        if(suelo == null)
        {
            suelo = CargadorImagenes.hacerOpaca(CargadorImagenes.crearPlaceholder(128, 128, new Color(50, 42, 35)));
        }

        if(puerta == null)
        {
            puerta = listaParedes.get(0);
        }

        paredes = listaParedes.toArray(new BufferedImage[0]);
    }

    public BufferedImage getSuelo()
    {
        return suelo;
    }

    public BufferedImage getPared(int tipo)
    {
        if(tipo == 9)
        {
            return puerta;
        }

        int indice = (tipo - 1) % paredes.length;

        if(indice < 0)
        {
            indice = 0;
        }

        return paredes[indice];
    }

    public void pintarColumna(Graphics g, int xPantalla, int anchoColumna, int inicio, int fin, int inicioReal, int altoPared, int tipoPared, double wallX, int lado, double rayoDirX, double rayoDirY)
    {
        BufferedImage textura = getPared(tipoPared);

        int texX = (int)(wallX * textura.getWidth());

        if(texX < 0) texX = 0;
        if(texX >= textura.getWidth()) texX = textura.getWidth() - 1;

        if(lado == 0 && rayoDirX > 0)
        {
            texX = textura.getWidth() - texX - 1;
        }

        if(lado == 1 && rayoDirY < 0)
        {
            texX = textura.getWidth() - texX - 1;
        }

        int texturaYInicio = ((inicio - inicioReal) * textura.getHeight()) / altoPared;
        int texturaYFin = ((fin - inicioReal) * textura.getHeight()) / altoPared;

        if(texturaYInicio < 0) texturaYInicio = 0;
        if(texturaYFin >= textura.getHeight()) texturaYFin = textura.getHeight() - 1;
        if(texturaYFin <= texturaYInicio) texturaYFin = texturaYInicio + 1;

        g.drawImage(textura, xPantalla, inicio, xPantalla + anchoColumna, fin + 1, texX, texturaYInicio, texX + 1, texturaYFin, null);

        if(lado == 1)
        {
            g.setColor(new Color(0, 0, 0, 65));
            g.fillRect(xPantalla, inicio, anchoColumna, fin - inicio + 1);
        }
    }
}
