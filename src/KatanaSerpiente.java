public class KatanaSerpiente extends Arma
{
    public KatanaSerpiente(GestorSprites gestorSprites)
    {
        super(
            "Katana Serpiente",
            120,
            2.8,
            gestorSprites.crearKatanaSerpQuieta(),
            gestorSprites.crearKatanaSerpAtaque()
        );
    }
}
