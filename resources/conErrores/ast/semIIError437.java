///[Error:a|14]
// Parametro de tipo del metodo que oculta al de la clase: el retorno es el del metodo y no el argumento de la clase - ln: 14
class Caja<T> {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Alfa {
    void m()
    {
        Caja<Alfa> c = new Caja<Alfa>();
        Alfa a = c.identidad("x");
    }
}

class Init{
    static void main()
    { }
}
