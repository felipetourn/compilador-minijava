///[Error:fabricar|13]
// Sin argumentos de tipo explicitos ni destino, el parametro de tipo no se puede inferir - ln: 13
class Aa {
    static <T> T fabricar()
    {
        return null;
    }
}

class Init{
    static void main()
    {
        Aa.fabricar();
    }
}
