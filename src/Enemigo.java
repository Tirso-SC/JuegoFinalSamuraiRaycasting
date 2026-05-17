import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Enemigo extends Entidad
{
    private String tipo;
    private int vida;
    private int vidaMaxima;
    private double velocidad;
    private int rangoAtaque;
    private int danyo;
    private double escalaSprite;
    private boolean activo;

    private Animacion quieto;
    private Animacion andando;
    private Animacion atacando;
    private Animacion muriendo;
    private boolean modoQuieto;

    private boolean vivo;
    private boolean atacandoAhora;
    private boolean golpeHecho;
    private int esperaAtaque;
    private int tiempoCadaver;

    private Rectangle rectPantalla;
    private boolean visibleEnPantalla;
    private double distanciaPantalla;

    public Enemigo(String tipo, double x, double y, int vida, double velocidad, int rangoAtaque, int danyo, double escalaSprite, Animacion andando, Animacion atacando, Animacion muriendo)
    {
        super(x, y);

        this.tipo = tipo;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.velocidad = velocidad;
        this.rangoAtaque = rangoAtaque;
        this.danyo = danyo;
        this.escalaSprite = escalaSprite;
        this.quieto = andando;
        this.andando = andando;
        this.atacando = atacando;
        this.muriendo = muriendo;
        modoQuieto = false;

        vivo = true;
        activo = true;
        atacandoAhora = false;
        golpeHecho = false;
        esperaAtaque = 0;
        tiempoCadaver = 90;

        rectPantalla = new Rectangle(0, 0, 0, 0);
        visibleEnPantalla = false;
        distanciaPantalla = 999999;
    }

    public void actualizar(Jugador jugador, Mapa mapa)
    {
        visibleEnPantalla = false;

        if(!activo)
        {
            return;
        }

        if(modoQuieto)
        {
            quieto.actualizar();
            return;
        }

        if(!vivo)
        {
            muriendo.actualizar();

            if(muriendo.estaTerminada())
            {
                tiempoCadaver--;
            }

            return;
        }

        if(esperaAtaque > 0)
        {
            esperaAtaque--;
        }

        Rectangle zonaAtaque = getRectanguloAtaque();
        boolean cerca = zonaAtaque.intersects(jugador.getRectangulo());
        boolean puedeVer = !mapa.hayParedEntre(x, y, jugador.getX(), jugador.getY());

        if(cerca && puedeVer)
        {
            atacar(jugador);
        }
        else
        {
            atacandoAhora = false;
            golpeHecho = false;
            moverHaciaJugador(jugador, mapa);
            andando.actualizar();
        }
    }

    void moverHaciaJugador(Jugador jugador, Mapa mapa)
    {
        double dx = jugador.getX() - x;
        double dy = jugador.getY() - y;
        double distancia = Math.sqrt(dx * dx + dy * dy);

        double distanciaMinima;

        if(tipo.equals("Oni"))
        {
            distanciaMinima = 0.78;
        }
        else
        {
            distanciaMinima = 0.52;
        }

        if(distancia < distanciaMinima)
        {
            return;
        }

        double moverX = dx / distancia * velocidad;
        double moverY = dy / distancia * velocidad;

        double nuevoX = x + moverX;
        double nuevoY = y + moverY;

        Rectangle futuroX = new Rectangle((int)(nuevoX * 100) - 28, (int)(y * 100) - 28, 56, 56);
        Rectangle futuroY = new Rectangle((int)(x * 100) - 28, (int)(nuevoY * 100) - 28, 56, 56);

        if(mapa.esLibreConMargen(nuevoX, y, 0.22) && !futuroX.intersects(jugador.getRectangulo()))
        {
            x = nuevoX;
        }

        if(mapa.esLibreConMargen(x, nuevoY, 0.22) && !futuroY.intersects(jugador.getRectangulo()))
        {
            y = nuevoY;
        }
    }

    void atacar(Jugador jugador)
    {
        if(esperaAtaque > 0)
        {
            return;
        }

        if(!atacandoAhora)
        {
            atacandoAhora = true;
            golpeHecho = false;
            atacando.reiniciar();
        }

        atacando.actualizar();

        int mitad = atacando.getNumeroFrames() / 2;

        if(!golpeHecho && atacando.getFrameActual() >= mitad)
        {
            if(getRectanguloAtaque().intersects(jugador.getRectangulo()))
            {
                jugador.recibirDanyo(danyo);
            }

            golpeHecho = true;
        }

        if(atacando.estaTerminada())
        {
            atacandoAhora = false;
            golpeHecho = false;
            esperaAtaque = 32;
        }
    }

    Rectangle getRectanguloAtaque()
    {
        int cx = (int)(x * 100);
        int cy = (int)(y * 100);

        return new Rectangle(cx - rangoAtaque / 2, cy - rangoAtaque / 2, rangoAtaque, rangoAtaque);
    }

    public void recibirDanyo(int cantidad)
    {
        if(!vivo)
        {
            return;
        }

        vida = vida - cantidad;

        if(vida <= 0)
        {
            vida = 0;
            vivo = false;
            muriendo.reiniciar();
        }
    }

    public boolean estaVivo()
    {
        return vivo;
    }

    public boolean debeBorrarse()
    {
        return !vivo && muriendo.estaTerminada() && tiempoCadaver <= 0;
    }

    public BufferedImage getImagen()
    {
        if(!vivo)
        {
            return muriendo.getFrame();
        }

        if(modoQuieto)
        {
            return quieto.getFrame();
        }

        if(atacandoAhora)
        {
            return atacando.getFrame();
        }

        return andando.getFrame();
    }

    public void setAnimacionQuieto(Animacion quieto)
    {
        this.quieto = quieto;
    }

    public void setModoQuieto(boolean modoQuieto)
    {
        this.modoQuieto = modoQuieto;
    }

    public String getTipo()
    {
        return tipo;
    }

    public int getVida()
    {
        return vida;
    }

    public int getVidaMaxima()
    {
        return vidaMaxima;
    }

    public double getEscalaSprite()
    {
        return escalaSprite;
    }

    public void setActivo(boolean activo)
    {
        this.activo = activo;
    }

    public boolean isActivo()
    {
        return activo;
    }

    public void setRectPantalla(Rectangle rectPantalla)
    {
        this.rectPantalla = rectPantalla;
    }

    public Rectangle getRectPantalla()
    {
        return rectPantalla;
    }

    public void setVisibleEnPantalla(boolean visibleEnPantalla)
    {
        this.visibleEnPantalla = visibleEnPantalla;
    }

    public boolean isVisibleEnPantalla()
    {
        return visibleEnPantalla;
    }

    public void setDistanciaPantalla(double distanciaPantalla)
    {
        this.distanciaPantalla = distanciaPantalla;
    }

    public double getDistanciaPantalla()
    {
        return distanciaPantalla;
    }

    @Override
    public Rectangle getRectangulo()
    {
        return new Rectangle((int)(x * 100) - 30, (int)(y * 100) - 30, 60, 60);
    }
}
