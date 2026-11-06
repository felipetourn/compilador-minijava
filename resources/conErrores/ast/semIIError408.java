///[Error:identidad|14]
// Argumentos de tipo explicitos: el argumento no conforma con el parametro instanciado (T = String, se pasa un Aa) - ln: 14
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
        var s = a.<String>identidad(new Aa());
    }
}
