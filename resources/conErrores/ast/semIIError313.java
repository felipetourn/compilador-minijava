///[Error:instanceof|8]
// instanceof de un arreglo de referencias contra una interfaz - ln: 8
interface Forma { }

class Alfa {
    boolean m(Alfa[] v)
    {
        return v instanceof Forma;
    }
}

class Init{
    static void main()
    { }
}
