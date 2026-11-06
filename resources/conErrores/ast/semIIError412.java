///[Error:T|14]
// El argumento de tipo explicito T no esta en alcance en un metodo no generico - ln: 14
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
        var s = a.<T>identidad("x");
    }
}
