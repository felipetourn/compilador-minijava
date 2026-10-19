///[Error:instanceof|10]
// instanceof de una interfaz contra una clase final que no la implementa - ln: 10
interface Forma { }

final class Hoja { }

class Alfa {
    boolean m(Forma f)
    {
        return f instanceof Hoja;
    }
}

class Init{
    static void main()
    { }
}
