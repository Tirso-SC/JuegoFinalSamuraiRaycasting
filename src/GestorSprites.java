import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GestorSprites
{
    BufferedImage[] menu;
    BufferedImage[] katanaNormal;
    BufferedImage[] katanaSerp;
    BufferedImage[] katanaSerpIntro;

    BufferedImage[] zombieRun;
    BufferedImage[] zombieAttack;
    BufferedImage[] zombieDead;

    BufferedImage[] oniIdle;
    BufferedImage[] oniRun;
    BufferedImage[] oniAttack;
    BufferedImage[] oniDead;

    BufferedImage iconoSerpiente;
    BufferedImage iconoVida;
    BufferedImage sangreMuerte;

    public GestorSprites()
    {
        cargarMenu();
        cargarArmas();
        cargarEnemigos();
        cargarObjetos();
    }

    void cargarMenu()
    {
        menu = CargadorImagenes.cargarCarpeta("assets/Menu");
    }

    void cargarArmas()
    {
        katanaNormal = cargarSecuenciaSimple("assets/armas/Katana/katana", ".png", 100);

        katanaSerp = cargarSecuenciaSimple("assets/armas/KatanaSerp/katana_serp_", ".png", 100);
        katanaSerpIntro = cargarSecuenciaSimple("assets/armas/KatanaSerp/katana_serp_intro_", ".png", 100);

        if(katanaSerp.length == 1)
        {
            katanaSerp = katanaNormal;
        }

        if(katanaSerpIntro.length == 1)
        {
            katanaSerpIntro = katanaSerp;
        }
    }

    void cargarEnemigos()
    {
        zombieRun = cargarSecuenciaSimple("assets/enemigos/zombie/monster_zombies_walk", ".png", 100);

        if(zombieRun.length == 1)
        {
            zombieRun = cargarSecuenciaSimple("assets/enemigos/zombie/monsters_zombies", ".png", 100);
        }

        zombieAttack = cargarSecuenciaSimple("assets/enemigos/zombie/monster_zombies_attack", ".png", 100);
        zombieDead = cargarSecuenciaSimple("assets/enemigos/zombie/monster_zombies_dead", ".png", 100);

        if(zombieAttack.length == 1) zombieAttack = zombieRun;
        if(zombieDead.length == 1) zombieDead = zombieRun;

        oniIdle = cargarSecuenciaConCeros("assets/enemigos/OniSamurai/Oni_Samurai_Animacion_Idle_", ".png", 100, 4);
        oniRun = cargarSecuenciaConCeros("assets/enemigos/OniSamurai/Oni_Samurai_Animacion_Run_", ".png", 100, 4);
        oniAttack = cargarSecuenciaConCeros("assets/enemigos/OniSamurai/Oni_Samurai_Animacion_Attack_", ".png", 100, 4);
        oniDead = cargarSecuenciaConCeros("assets/enemigos/OniSamurai/Oni_Samurai_Animacion_muerte_", ".png", 100, 4);

        if(oniDead.length == 1)
        {
            oniDead = cargarSecuenciaConCeros("assets/enemigos/OniSamurai/Oni_Samurai_Animacion_Muerte_", ".png", 100, 4);
        }

        if(oniRun.length == 1) oniRun = oniIdle;
        if(oniAttack.length == 1) oniAttack = oniRun;
        if(oniDead.length == 1) oniDead = oniIdle;
    }

    void cargarObjetos()
    {
        iconoSerpiente = CargadorImagenes.cargarImagen("assets/objetos/katanaserp-icon.png");
        iconoVida = CargadorImagenes.cargarImagen("assets/objetos/powerup_vida.png");
        sangreMuerte = CargadorImagenes.cargarImagen("assets/efectos/Drip_1.png");
    }

    BufferedImage[] cargarSecuenciaSimple(String prefijo, String extension, int maximo)
    {
        ArrayList<BufferedImage> frames = new ArrayList<BufferedImage>();

        for(int i = 0; i < maximo; i++)
        {
            String ruta = prefijo + i + extension;

            if(CargadorImagenes.existe(ruta))
            {
                frames.add(CargadorImagenes.cargarImagen(ruta));
            }
        }

        if(frames.size() == 0)
        {
            frames.add(CargadorImagenes.crearPlaceholder(1440, 810, Color.RED));
        }

        return frames.toArray(new BufferedImage[0]);
    }

    BufferedImage[] cargarSecuenciaConCeros(String prefijo, String extension, int maximo, int digitos)
    {
        ArrayList<BufferedImage> frames = new ArrayList<BufferedImage>();

        for(int i = 0; i < maximo; i++)
        {
            String numero = String.format("%0" + digitos + "d", i);
            String ruta = prefijo + numero + extension;

            if(CargadorImagenes.existe(ruta))
            {
                frames.add(CargadorImagenes.cargarImagen(ruta));
            }
        }

        if(frames.size() == 0)
        {
            frames.add(CargadorImagenes.crearPlaceholder(120, 180, Color.RED));
        }

        return frames.toArray(new BufferedImage[0]);
    }

    public Animacion crearKatanaNormalQuieta()
    {
        BufferedImage[] quieta = new BufferedImage[1];
        quieta[0] = katanaNormal[0];
        return new Animacion(quieta, 20, true);
    }

    public Animacion crearKatanaNormalAtaque()
    {
        return new Animacion(katanaNormal, 4, false);
    }

    public Animacion crearKatanaSerpQuieta()
    {
        BufferedImage[] quieta = new BufferedImage[1];
        quieta[0] = katanaSerp[0];
        return new Animacion(quieta, 20, true);
    }

    public Animacion crearKatanaSerpAtaque()
    {
        return new Animacion(katanaSerp, 4, false);
    }

    public AnimacionPantalla crearIntroSerpiente()
    {
        return new AnimacionPantalla(katanaSerpIntro, 10, false);
    }

    public AnimacionPantalla crearMenu()
    {
        return new AnimacionPantalla(menu, 6, true);
    }

    public Animacion crearZombieRun()
    {
        return new Animacion(zombieRun, 7, true);
    }

    public Animacion crearZombieAttack()
    {
        return new Animacion(zombieAttack, 4, false);
    }

    public Animacion crearZombieDead()
    {
        return new Animacion(zombieDead, 8, false);
    }

    public Animacion crearOniIdle()
    {
        return new Animacion(oniIdle, 12, true);
    }

    public Animacion crearOniRun()
    {
        return new Animacion(oniRun, 7, true);
    }

    public Animacion crearOniAttack()
    {
        return new Animacion(oniAttack, 4, false);
    }

    public Animacion crearOniDead()
    {
        return new Animacion(oniDead, 9, false);
    }

    public BufferedImage getOniIdleFrame()
    {
        return oniIdle[0];
    }

    public BufferedImage getIconoSerpiente()
    {
        return iconoSerpiente;
    }

    public BufferedImage getIconoVida()
    {
        return iconoVida;
    }

    public BufferedImage getSangreMuerte()
    {
        return sangreMuerte;
    }
}
