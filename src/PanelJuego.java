import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JPanel;

public class PanelJuego extends JPanel implements Runnable
{
    static final int MENU = 0;
    static final int HISTORIA = 1;
    static final int JUGANDO = 2;
    static final int INTRO_ESPADA = 3;
    static final int CINEMATICA_BOSS = 4;
    static final int MUERTE = 5;
    static final int VICTORIA = 6;

    int estado = MENU;

    GestorSprites gestorSprites;
    Mapa mapa;
    Jugador jugador;
    MotorRaycasting motor;
    MiniMapa miniMapa;

    ArrayList<Enemigo> enemigos;
    ArrayList<ObjetoRecogible> objetos;

    Arma armaActual;
    KatanaNormal katanaNormal;
    KatanaSerpiente katanaSerpiente;

    AnimacionPantalla menuAnimacion;
    AnimacionPantalla introSerpiente;

    HashMap<Integer, Boolean> teclas;

    Thread hilo;
    int FPS = 60;

    int opcionMenu = 0;
    boolean espacioPulsado = false;
    boolean enterPulsado = false;
    boolean arribaPulsada = false;
    boolean abajoPulsada = false;

    int hitMarker = 0;
    int historiaTimer = 0;
    int bossTimer = 0;

    boolean espadaAparecida = false;
    boolean espadaRecogida = false;
    boolean bossActivado = false;

    Enemigo boss;

    public PanelJuego()
    {
        this.setFocusable(true);
        this.setDoubleBuffered(true);

        teclas = new HashMap<Integer, Boolean>();

        gestorSprites = new GestorSprites();
        menuAnimacion = gestorSprites.crearMenu();
        introSerpiente = gestorSprites.crearIntroSerpiente();

        motor = new MotorRaycasting();
        miniMapa = new MiniMapa();

        this.addKeyListener(new KeyAdapter()
        {
            @Override
            public void keyPressed(KeyEvent e)
            {
                teclas.put(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e)
            {
                teclas.put(e.getKeyCode(), false);
            }
        });

        hilo = new Thread(this);
        hilo.start();
    }

    @Override
    public void run()
    {
        while(true)
        {
            actualizar();
            repaint();

            try
            {
                Thread.sleep(1000 / FPS);
            }
            catch(InterruptedException e)
            {
                e.printStackTrace();
            }
        }
    }

    void iniciarPartida()
    {
        mapa = new Mapa();
        jugador = new Jugador(2.5, 2.5);

        enemigos = new ArrayList<Enemigo>();
        objetos = new ArrayList<ObjetoRecogible>();

        katanaNormal = new KatanaNormal(gestorSprites);
        katanaSerpiente = new KatanaSerpiente(gestorSprites);
        armaActual = katanaNormal;

        objetos.add(new ObjetoRecogible(4.5, 7.5, "vida", gestorSprites.getIconoVida(), 0.22));
        objetos.add(new ObjetoRecogible(15.5, 3.5, "vida", gestorSprites.getIconoVida(), 0.22));
        objetos.add(new ObjetoRecogible(15.5, 2.5, "vida", gestorSprites.getIconoVida(), 0.22));
        objetos.add(new ObjetoRecogible(17.5, 3.5, "espada", gestorSprites.getIconoSerpiente(), 0.45));
        objetos.add(new ObjetoRecogible(38.5, 3.5, "vida", gestorSprites.getIconoVida(), 0.22));
        objetos.add(new ObjetoRecogible(11.5, 16.5, "vida", gestorSprites.getIconoVida(), 0.22));
        espadaAparecida = true;

        enemigos.add(crearZombie(11.5, 5.5));
        enemigos.add(crearZombie(5.5, 7.5));
        enemigos.add(crearZombie(5.5, 12.5));
        enemigos.add(crearZombie(4.5, 14.5));
        enemigos.add(crearZombie(2.5, 13.5));
        enemigos.add(crearZombie(3.5, 15.5));
        enemigos.add(crearZombie(18.5, 15.5));
        enemigos.add(crearZombie(23.5, 16.5));
        enemigos.add(crearZombie(26.5, 14.5));
        enemigos.add(crearZombie(27.5, 9.5));
        enemigos.add(crearZombie(28.5, 5.5));
        enemigos.add(crearZombie(26.5, 3.5));
        enemigos.add(crearZombie(35.5, 3.5));
        enemigos.add(crearZombie(11.5, 8.5));
        enemigos.add(crearZombie(11.5, 2.5));

        boss = crearOni(37.5, 12.5);
        boss.setActivo(false);
        enemigos.add(boss);

        espadaRecogida = false;
        bossActivado = false;
        bossTimer = 0;
        historiaTimer = 0;
        hitMarker = 0;

        estado = HISTORIA;
    }

    Enemigo crearZombie(double x, double y)
    {
        return new Enemigo(
            "Zombie",
            x,
            y,
            120,
            0.018,
            90,
            5,
            0.55,
            gestorSprites.crearZombieRun(),
            gestorSprites.crearZombieAttack(),
            gestorSprites.crearZombieDead()
        );
    }

    Enemigo crearOni(double x, double y)
    {
        Enemigo oni = new Enemigo(
            "Oni",
            x,
            y,
            650,
            0.015,
            125,
            12,
            1.15,
            gestorSprites.crearOniRun(),
            gestorSprites.crearOniAttack(),
            gestorSprites.crearOniDead()
        );

        // Para la cinemática uso la pose idle, pero sigue siendo el enemigo real del mapa.
        oni.setAnimacionQuieto(gestorSprites.crearOniIdle());

        return oni;
    }

    void actualizar()
    {
        if(estado == MENU)
        {
            actualizarMenu();
        }
        else if(estado == HISTORIA)
        {
            actualizarHistoria();
        }
        else if(estado == JUGANDO)
        {
            actualizarJuego();
        }
        else if(estado == INTRO_ESPADA)
        {
            actualizarIntroEspada();
        }
        else if(estado == CINEMATICA_BOSS)
        {
            actualizarCinematicaBoss();
        }
        else if(estado == MUERTE || estado == VICTORIA)
        {
            if(pulsada(KeyEvent.VK_ENTER) && !enterPulsado)
            {
                enterPulsado = true;
                estado = MENU;
            }

            if(!pulsada(KeyEvent.VK_ENTER))
            {
                enterPulsado = false;
            }
        }
    }

    void actualizarMenu()
    {
        menuAnimacion.actualizar();

        if(pulsada(KeyEvent.VK_UP) && !arribaPulsada)
        {
            opcionMenu--;
            if(opcionMenu < 0) opcionMenu = 1;
            arribaPulsada = true;
        }

        if(!pulsada(KeyEvent.VK_UP)) arribaPulsada = false;

        if(pulsada(KeyEvent.VK_DOWN) && !abajoPulsada)
        {
            opcionMenu++;
            if(opcionMenu > 1) opcionMenu = 0;
            abajoPulsada = true;
        }

        if(!pulsada(KeyEvent.VK_DOWN)) abajoPulsada = false;

        if(pulsada(KeyEvent.VK_ENTER) && !enterPulsado)
        {
            enterPulsado = true;

            if(opcionMenu == 0)
            {
                iniciarPartida();
            }
            else
            {
                System.exit(0);
            }
        }

        if(!pulsada(KeyEvent.VK_ENTER)) enterPulsado = false;
    }

    void actualizarHistoria()
    {
        historiaTimer++;

        if(historiaTimer > 420 || (pulsada(KeyEvent.VK_ENTER) && !enterPulsado))
        {
            enterPulsado = true;
            estado = JUGANDO;
        }

        if(!pulsada(KeyEvent.VK_ENTER)) enterPulsado = false;
    }

    void actualizarJuego()
    {
        if(pulsada(KeyEvent.VK_W))
        {
            jugador.mover(0.070, mapa, enemigos);
        }

        if(pulsada(KeyEvent.VK_S))
        {
            jugador.mover(-0.070, mapa, enemigos);
        }

        if(pulsada(KeyEvent.VK_A))
        {
            jugador.girar(-0.045);
        }

        if(pulsada(KeyEvent.VK_D))
        {
            jugador.girar(0.045);
        }

        mapa.abrirPuertasCerca(jugador);

        if(pulsada(KeyEvent.VK_SPACE) && !espacioPulsado)
        {
            if(armaActual.atacar())
            {
                comprobarGolpe();
            }

            espacioPulsado = true;
        }

        if(!pulsada(KeyEvent.VK_SPACE))
        {
            espacioPulsado = false;
        }

        armaActual.actualizar();
        jugador.actualizar();

        if(hitMarker > 0)
        {
            hitMarker--;
        }

        actualizarObjetos();
        actualizarEnemigos();

        if(!bossActivado && jugador.getX() > 35.0 && espadaRecogida)
        {
            boss.setActivo(true);
            boss.setModoQuieto(true);

            estado = CINEMATICA_BOSS;
            bossTimer = 0;
        }

        if(jugador.estaMuerto())
        {
            estado = MUERTE;
        }

        if(boss != null && !boss.estaVivo())
        {
            estado = VICTORIA;
        }
    }

    void actualizarObjetos()
    {
        Rectangle jugadorRect = jugador.getRectangulo();

        for(int i = 0; i < objetos.size(); i++)
        {
            ObjetoRecogible o = objetos.get(i);

            if(!o.isRecogido() && o.getRectangulo().intersects(jugadorRect))
            {
                if(o.getTipo().equals("vida"))
                {
                    jugador.curar(30);
                    o.setRecogido(true);
                }
                else if(o.getTipo().equals("espada"))
                {
                    o.setRecogido(true);
                    espadaRecogida = true;
                    introSerpiente.reiniciar();
                    estado = INTRO_ESPADA;
                }
            }
        }
    }

    void actualizarEnemigos()
    {
        for(int i = enemigos.size() - 1; i >= 0; i--)
        {
            Enemigo e = enemigos.get(i);
            e.actualizar(jugador, mapa);

            if(e.debeBorrarse() && !e.getTipo().equals("Oni"))
            {
                enemigos.remove(i);
            }
        }
    }

    void actualizarIntroEspada()
    {
        introSerpiente.actualizar();

        if(introSerpiente.estaTerminada())
        {
            armaActual = katanaSerpiente;
            estado = JUGANDO;
        }
    }

    void actualizarCinematicaBoss()
    {
        bossTimer++;

        if(bossTimer > 170)
        {
            bossActivado = true;
            boss.setActivo(true);
            boss.setModoQuieto(false);
            estado = JUGANDO;
        }
    }

    void comprobarGolpe()
    {
        Rectangle centro = new Rectangle(getWidth() / 2 - 75, getHeight() / 2 - 75, 150, 150);

        Enemigo elegido = null;
        double menorDistancia = 999999;

        for(int i = 0; i < enemigos.size(); i++)
        {
            Enemigo e = enemigos.get(i);

            if(e.estaVivo() && e.isActivo() && e.isVisibleEnPantalla())
            {
                if(e.getRectPantalla().intersects(centro))
                {
                    double dx = e.getX() - jugador.getX();
                    double dy = e.getY() - jugador.getY();
                    double distancia = Math.sqrt(dx * dx + dy * dy);

                    if(distancia <= armaActual.getAlcanceMaximo() && e.getDistanciaPantalla() < menorDistancia)
                    {
                        elegido = e;
                        menorDistancia = e.getDistanciaPantalla();
                    }
                }
            }
        }

        if(elegido != null)
        {
            elegido.recibirDanyo(armaActual.getDanyo());
            hitMarker = 10;
        }
    }

    boolean pulsada(int tecla)
    {
        if(teclas.containsKey(tecla))
        {
            return teclas.get(tecla);
        }

        return false;
    }

    @Override
    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if(estado == MENU)
        {
            pintarMenu(g);
        }
        else if(estado == HISTORIA)
        {
            pintarHistoria(g);
        }
        else if(estado == JUGANDO)
        {
            pintarJuego(g);
        }
        else if(estado == INTRO_ESPADA)
        {
            pintarIntroEspada(g);
        }
        else if(estado == CINEMATICA_BOSS)
        {
            pintarJuego(g);
            pintarCinematicaBoss(g);
        }
        else if(estado == MUERTE)
        {
            pintarMuerte(g);
        }
        else if(estado == VICTORIA)
        {
            pintarVictoria(g);
        }
    }

    void pintarJuego(Graphics g)
    {
        motor.pintar(g, getWidth(), getHeight(), mapa, jugador, enemigos, objetos);

        int miniX = getWidth() - mapa.getColumnas() * 4 - 20;
        miniMapa.pintar(g, miniX, 20, mapa, jugador, enemigos);

        armaActual.pintar(g, getWidth(), getHeight());
        pintarReticula(g);
        pintarHUD(g);
        pintarBarraBoss(g);

        if(jugador.getTiempoRojo() > 0)
        {
            g.setColor(new Color(255, 0, 0, 85));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    void pintarMenu(Graphics g)
    {
        menuAnimacion.pintar(g, getWidth(), getHeight());

        g.setColor(new Color(0, 0, 0, 130));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(new Font("Serif", Font.BOLD, 54));
        g.setColor(Color.BLACK);
        g.drawString("KATANA ONI", 323, 153);
        g.setColor(new Color(210, 30, 30));
        g.drawString("KATANA ONI", 320, 150);

        g.setFont(new Font("Serif", Font.BOLD, 36));

        if(opcionMenu == 0) g.setColor(new Color(255, 220, 120));
        else g.setColor(Color.WHITE);

        g.drawString("> JUGAR", 420, 330);

        if(opcionMenu == 1) g.setColor(new Color(255, 220, 120));
        else g.setColor(Color.WHITE);

        g.drawString("> SALIR", 420, 385);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Flechas + ENTER", 425, 450);
    }

    void pintarHistoria(Graphics g)
    {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(new Font("Serif", Font.BOLD, 30));
        g.setColor(new Color(220, 220, 220));

        g.drawString("Tu familia cayó bajo las llamas del Rey Demonio.", 160, 210);
        g.drawString("Solo queda una promesa: atravesar su castillo y cobrar venganza.", 115, 270);
        g.drawString("Un viejo amigo habló de una reliquia oculta:", 190, 330);
        g.drawString("la Katana Serpiente, capaz de cortar carne infernal.", 155, 390);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.GRAY);
        g.drawString("Pulsa ENTER para continuar", 390, 500);
    }

    void pintarIntroEspada(Graphics g)
    {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        introSerpiente.pintar(g, getWidth(), getHeight());

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, getHeight() - 120, getWidth(), 120);

        g.setFont(new Font("Serif", Font.BOLD, 30));
        g.setColor(new Color(255, 215, 120));
        g.drawString("Has encontrado la Katana Serpiente.", 270, getHeight() - 70);
    }

    void pintarCinematicaBoss(Graphics g)
    {
        // No dibujo un PNG encima.
        // Primero se pinta el juego normal con pintarJuego(g), y encima solo pongo franjas negras.
        // Así el boss que se ve es el enemigo real dentro del mapa.

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), 90);
        g.fillRect(0, getHeight() - 90, getWidth(), 90);

        g.setFont(new Font("Serif", Font.BOLD, 34));
        g.setColor(new Color(220, 40, 40));
        g.drawString("EL REY DEMONIO APARECE", 295, 70);

        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString("Prepárate...", 445, getHeight() - 40);
    }

    void pintarMuerte(Graphics g)
    {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        BufferedImage sangre = gestorSprites.getSangreMuerte();

        if(sangre != null)
        {
            g.drawImage(sangre, 0, 0, getWidth(), getHeight(), null);
        }

        g.setFont(new Font("Serif", Font.BOLD, 54));
        g.setColor(new Color(180, 0, 0));
        g.drawString("HAS MUERTO", 335, 260);

        g.setFont(new Font("Serif", Font.BOLD, 26));
        g.setColor(Color.WHITE);
        g.drawString("Al fin te reunirás con tu familia...", 300, 330);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Pulsa ENTER para volver al menú", 365, 450);
    }

    void pintarVictoria(Graphics g)
    {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(new Font("Serif", Font.BOLD, 48));
        g.setColor(new Color(255, 210, 100));
        g.drawString("VENGANZA CUMPLIDA", 265, 250);

        g.setFont(new Font("Serif", Font.BOLD, 26));
        g.setColor(Color.WHITE);
        g.drawString("Has vengado a tu familia y el castillo vuelve al silencio.", 160, 330);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Pulsa ENTER para volver al menú", 365, 450);
    }

    void pintarReticula(Graphics g)
    {
        int x = getWidth() / 2;
        int y = getHeight() / 2;

        g.setColor(Color.WHITE);
        g.drawLine(x - 10, y, x - 3, y);
        g.drawLine(x + 3, y, x + 10, y);
        g.drawLine(x, y - 10, x, y - 3);
        g.drawLine(x, y + 3, x, y + 10);

        if(hitMarker > 0)
        {
            g.setColor(Color.YELLOW);
            g.drawLine(x - 16, y - 16, x - 7, y - 7);
            g.drawLine(x + 16, y - 16, x + 7, y - 7);
            g.drawLine(x - 16, y + 16, x - 7, y + 7);
            g.drawLine(x + 16, y + 16, x + 7, y + 7);
        }
    }

    void pintarHUD(Graphics g)
    {
        int x = 20;
        int y = 20;
        int ancho = 220;
        int alto = 24;

        double porcentaje = jugador.getVida() / (double)jugador.getVidaMaxima();
        int anchoVida = (int)(ancho * porcentaje);

        g.setColor(Color.BLACK);
        g.fillRect(x - 3, y - 3, ancho + 6, alto + 6);

        g.setColor(new Color(20, 70, 20));
        g.fillRect(x, y, ancho, alto);

        g.setColor(new Color(40, 220, 70));
        g.fillRect(x, y, anchoVida, alto);

        g.setColor(Color.WHITE);
        g.drawRect(x, y, ancho, alto);

        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("VIDA", x + 85, y + 18);

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString("WASD mover | ESPACIO atacar | Arma: " + armaActual.getNombre(), 20, getHeight() - 25);
    }

    void pintarBarraBoss(Graphics g)
    {
        if(boss == null || !boss.estaVivo() || !bossActivado)
        {
            return;
        }

        int ancho = 420;
        int alto = 24;

        int x = getWidth() / 2 - ancho / 2;
        int y = getHeight() - 75;

        double porcentaje = boss.getVida() / (double)boss.getVidaMaxima();
        int anchoVida = (int)(ancho * porcentaje);

        g.setColor(Color.BLACK);
        g.fillRect(x - 4, y - 4, ancho + 8, alto + 8);

        g.setColor(new Color(50, 0, 0));
        g.fillRect(x, y, ancho, alto);

        g.setColor(new Color(180, 0, 0));
        g.fillRect(x, y, anchoVida, alto);

        g.setColor(Color.WHITE);
        g.drawRect(x, y, ancho, alto);

        g.setFont(new Font("Serif", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString("REY DEMONIO", x + 145, y - 8);
    }
}
