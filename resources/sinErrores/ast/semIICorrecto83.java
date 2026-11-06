// Argumento de tipo explicito que es el parametro de tipo de la clase, y metodo generico que oculta al de la clase llamado con argumento explicito
class Caja<T> {
    T dato;

    <T> T ocultar(T x)
    {
        return x;
    }

    T propio(T x)
    {
        return this.<T>ocultar(x);
    }
}

class Init{
    static void main()
    {
        var c = new Caja<String>();
        Init i = c.<Init>ocultar(new Init());
        String s = c.propio("x");
    }
}
