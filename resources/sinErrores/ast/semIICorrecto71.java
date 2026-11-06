// Metodos genericos dentro de una clase generica: parametro propio distinto, parametro que oculta al de la clase y mezcla de ambos
class Caja<T> {
    T dato;

    <U> U otro(U x)
    {
        return x;
    }

    <T> T ocultar(T x)
    {
        return x;
    }

    <U> T mezcla(U x)
    {
        return dato;
    }
}

class Init{
    static void main()
    {
        var c = new Caja<String>();
        String s = c.mezcla(new Init());
        Init i = c.otro(new Init());
    }
}
