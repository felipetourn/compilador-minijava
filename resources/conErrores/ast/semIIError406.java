///[Error:identidad|14]
// Argumentos de tipo explicitos: cantidad distinta de la de parametros de tipo del metodo - ln: 14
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
        String s = a.<String, String>identidad("x");
    }
}
