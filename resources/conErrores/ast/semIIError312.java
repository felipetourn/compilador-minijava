///[Error:instanceof|6]
// instanceof de un arreglo contra una clase distinta de Object - ln: 6
class Alfa {
    boolean m(int[] v)
    {
        return v instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
