// Llamadas genericas anidadas: el resultado de una llamada generica como argumento de otra, y en las ramas de un ternario con destino
class Aa {
    static <T> T est(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        String s = Aa.est(Aa.est("x"));
        var b = true;
        String t = b ? Aa.est("a") : Aa.est("b");
        String u = Aa.<String>est(Aa.<String>est("c"));
    }
}
