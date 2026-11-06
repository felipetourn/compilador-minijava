///[Error:i|14]
// Argumento de tipo explicito incompatible con el destino: String no conforma con Init - ln: 14
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        Init i = a.<String>identidad("x");
    }
}
