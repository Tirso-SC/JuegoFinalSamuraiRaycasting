import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;

import javax.imageio.ImageIO;

public class CargadorImagenes
{
    static File buscarArchivo(String ruta)
    {
        String[] rutas =
        {
            ruta,
            "src/" + ruta,
            "../" + ruta,
            "../src/" + ruta
        };

        for(int i = 0; i < rutas.length; i++)
        {
            File archivo = new File(rutas[i]);

            if(archivo.exists())
            {
                return archivo;
            }
        }

        return null;
    }

    public static BufferedImage cargarImagen(String ruta)
    {
        try
        {
            InputStream entrada = CargadorImagenes.class.getResourceAsStream("/" + ruta);

            if(entrada != null)
            {
                BufferedImage img = ImageIO.read(entrada);

                if(img != null)
                {
                    return img;
                }
            }
        }
        catch(Exception e)
        {
            System.out.println("Error cargando recurso: " + ruta);
        }

        try
        {
            File archivo = buscarArchivo(ruta);

            if(archivo != null)
            {
                BufferedImage img = ImageIO.read(archivo);

                if(img != null)
                {
                    return img;
                }
            }
        }
        catch(Exception e)
        {
            System.out.println("Error cargando archivo: " + ruta);
        }

        System.out.println("No se pudo cargar: " + ruta);
        return crearPlaceholder(128, 128, Color.MAGENTA);
    }

    public static boolean existe(String ruta)
    {
        if(buscarArchivo(ruta) != null)
        {
            return true;
        }

        InputStream entrada = CargadorImagenes.class.getResourceAsStream("/" + ruta);
        return entrada != null;
    }

    public static BufferedImage[] cargarCarpeta(String carpeta)
    {
        ArrayList<BufferedImage> imagenes = new ArrayList<BufferedImage>();

        String[] rutas =
        {
            carpeta,
            "src/" + carpeta,
            "../" + carpeta,
            "../src/" + carpeta
        };

        for(int r = 0; r < rutas.length; r++)
        {
            File dir = new File(rutas[r]);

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
                                    imagenes.add(img);
                                }
                            }
                            catch(Exception e)
                            {
                                System.out.println("Error cargando imagen de carpeta: " + archivos[i].getPath());
                            }
                        }
                    }
                }
            }
        }

        if(imagenes.size() == 0)
        {
            imagenes.add(crearPlaceholder(128, 128, Color.GRAY));
        }

        return imagenes.toArray(new BufferedImage[0]);
    }

    public static BufferedImage hacerOpaca(BufferedImage original)
    {
        BufferedImage nueva = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = nueva.createGraphics();

        g.setColor(new Color(35, 30, 26));
        g.fillRect(0, 0, nueva.getWidth(), nueva.getHeight());
        g.drawImage(original, 0, 0, null);

        g.dispose();
        return nueva;
    }

    public static BufferedImage crearPlaceholder(int ancho, int alto, Color color)
    {
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setColor(color);
        g.fillRect(0, 0, ancho, alto);
        g.setColor(Color.BLACK);
        g.drawRect(0, 0, ancho - 1, alto - 1);

        g.dispose();
        return img;
    }
}
