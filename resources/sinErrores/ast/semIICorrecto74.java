// Metodo generico declarado despues de un atributo inicializado y de un constructor, con locales de tipo T en el cuerpo
class Aa {
    int n = 3;

    Aa()
    { }

    <T> T identidad(T x)
    {
        T y = x;
        var z = y;
        return z;
    }

    <Z> Z metodo(Z y) {return y;}
}

class Init{
    static void main()
    { }
}
