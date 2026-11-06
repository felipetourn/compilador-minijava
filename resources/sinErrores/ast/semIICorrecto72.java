// Redefinicion de un metodo generico en una subclase y llamada por una variable de la clase padre
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Bb extends Aa {
    <T> T identidad(T x)
    {
        return null;
    }
}

class Init{
    static void main()
    {
        Aa a = new Bb();
        String s = a.identidad("x");
    }
}
