///[Error:noExiste|11]
// Rama de un ternario con una cadena erronea antes de una llamada generica: se reporta el error de la cadena - ln: 11
class Alfa {
    <T> T crear()
    {
        return null;
    }

    void m(boolean b)
    {
        String s = b ? this.noExiste().crear() : "x";
    }
}

class Init{
    static void main()
    { }
}
