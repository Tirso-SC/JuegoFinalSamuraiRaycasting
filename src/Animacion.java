import java.awt.image.BufferedImage;

public class Animacion
{
    private BufferedImage[] frames;
    private int frameActual;
    private int contador;
    private int velocidad;
    private boolean repetir;
    private boolean terminada;

    public Animacion(BufferedImage[] frames, int velocidad, boolean repetir)
    {
        this.frames = frames;
        this.velocidad = velocidad;
        this.repetir = repetir;

        frameActual = 0;
        contador = 0;
        terminada = false;
    }

    public void actualizar()
    {
        if(frames == null || frames.length == 0)
        {
            return;
        }

        if(terminada)
        {
            return;
        }

        contador++;

        if(contador >= velocidad)
        {
            contador = 0;
            frameActual++;

            if(frameActual >= frames.length)
            {
                if(repetir)
                {
                    frameActual = 0;
                }
                else
                {
                    frameActual = frames.length - 1;
                    terminada = true;
                }
            }
        }
    }

    public BufferedImage getFrame()
    {
        if(frames == null || frames.length == 0)
        {
            return null;
        }

        return frames[frameActual];
    }

    public void reiniciar()
    {
        frameActual = 0;
        contador = 0;
        terminada = false;
    }

    public boolean estaTerminada()
    {
        return terminada;
    }

    public int getFrameActual()
    {
        return frameActual;
    }

    public int getNumeroFrames()
    {
        if(frames == null)
        {
            return 0;
        }

        return frames.length;
    }
}
