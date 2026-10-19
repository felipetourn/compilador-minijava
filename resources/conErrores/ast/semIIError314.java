///[Error:instanceof|8]
// instanceof de un generico instanciado contra una clase no relacionada - ln: 8
class Caja<T> { }

class Alfa {
    boolean m(Caja<String> c)
    {
        return c instanceof String;
    }
}

class Init{
    static void main()
    { }
}
