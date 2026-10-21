///[Error:super|12]
// la llamada al constructor de un padre generico instanciado con un argumento que no conforma - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class Texto extends Caja<String> {
    Texto()
    {
        super(5);
    }
}

class Init{
    static void main()
    { }
}
