///[Error:Nada|14]
// Argumentos de tipo explicitos: el argumento de tipo no es un tipo declarado - ln: 14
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
        var s = a.<Nada>identidad("x");
    }
}
