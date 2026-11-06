// Metodos genericos con varios parametros de tipo, arreglos, tipos genericos instanciados con el parametro, retorno primitivo y void
class Caja<T> {
    T dato;
}

class Aa {
    <T, U> U segundo(T a, U b)
    {
        return b;
    }

    <T> T[] arreglo(T[] xs)
    {
        return xs;
    }

    <T> Caja<T> envolver(T x)
    {
        var c = new Caja<T>();
        c.dato = x;
        return c;
    }

    <T> int contar(T x)
    {
        return 1;
    }

    <T> void nada(T x)
    { }
}

class Init{
    static void main()
    { }
}
