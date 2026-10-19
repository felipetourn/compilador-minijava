///[Error:instanceof|10]
// instanceof de una clase final contra una interfaz que no implementa - ln: 10
interface Forma { }

final class Hoja { }

class Alfa {
    boolean m(Hoja h)
    {
        return h instanceof Forma;
    }
}

class Init{
    static void main()
    { }
}
