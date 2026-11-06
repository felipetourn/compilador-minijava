///[Error:identidad|11]
// Redefinicion de un metodo generico con distinta cantidad de parametros de tipo - ln: 11
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Bb extends Aa {
    <T, U> T identidad(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
