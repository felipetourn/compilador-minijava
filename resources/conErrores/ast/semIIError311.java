///[Error:instanceof|12]
// instanceof de una interfaz sellada contra una clase no relacionada con sus subtipos permitidos - ln: 12
sealed interface Figura permits Circulo { }

final class Circulo implements Figura { }

class Alfa { }

class Beta {
    boolean m(Figura f)
    {
        return f instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
