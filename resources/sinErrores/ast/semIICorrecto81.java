// Redefinicion de un metodo generico con otro nombre de parametro de tipo (equivalente por renombre, como en Java)
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Bb extends Aa {
    <U> U identidad(U x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        Aa a = new Bb();
        String s = a.identidad("x");
        String t = a.<String>identidad("y");
    }
}
