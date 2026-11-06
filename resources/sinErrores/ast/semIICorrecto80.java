// Argumento de tipo explicito generico anidado (con >> al cierre) y acceso a un atributo del resultado de una llamada generica
class Caja<T> {
    T dato;
}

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
        Caja<String> c = a.<Caja<String>>identidad(new Caja<String>());
        String d = a.identidad(new Caja<String>()).dato;
        String e = a.<Caja<String>>identidad(c).dato;
    }
}
