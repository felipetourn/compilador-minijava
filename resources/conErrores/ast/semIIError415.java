///[Error:identidad|13]
// Argumentos de tipo explicitos sobre super con cantidad incorrecta - ln: 13
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Bb extends Aa {
    String probar()
    {
        return super.<String, String>identidad("x");
    }
}

class Init{
    static void main()
    { }
}
