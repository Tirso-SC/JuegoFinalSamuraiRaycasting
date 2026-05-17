public class KatanaNormal extends Arma
{
    public KatanaNormal(GestorSprites gestorSprites)
    {
        super(
            "Katana",
            60,
            2.4,
            gestorSprites.crearKatanaNormalQuieta(),
            gestorSprites.crearKatanaNormalAtaque()
        );
    }
}
