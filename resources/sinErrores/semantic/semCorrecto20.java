///[SinErrores]
// Visibilidad explicita e implicita en todos los miembros

class Alfa {
    int implicito;
    public int publico;
    private int privado;

    Alfa() { }
    public Alfa(int a) { }
    private Alfa(int a, int b) { }

    void implicitoM() { }
    public void publicoM() { }
    private void privadoM() { }
    public static void estatico() { }
}
