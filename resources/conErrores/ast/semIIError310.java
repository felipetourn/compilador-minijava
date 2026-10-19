///[Error:instanceof|12]
// instanceof de una clase sellada cuyos subtipos permitidos son finales y no implementan la interfaz - ln: 12
interface Forma { }

sealed class Base permits Hoja { }

final class Hoja extends Base { }

class Alfa {
    boolean m(Base b)
    {
        return b instanceof Forma;
    }
}

class Init{
    static void main()
    { }
}
