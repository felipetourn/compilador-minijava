// Llamadas a metodos genericos: sin receptor, con this, desde un constructor, por variable, estatica por clase y encadenada
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }

    static <T> T estatico(T x)
    {
        return x;
    }

    String usar()
    {
        return identidad("a");
    }

    String usarThis()
    {
        return this.identidad("b");
    }

    Aa()
    {
        var s = identidad("c");
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        String s = a.identidad("d");
        var t = Aa.estatico("e");
        String u = new Aa().identidad(a).identidad("f");
        Object o = a.identidad(new Aa());
    }
}
