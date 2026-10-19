// instanceof con null, arreglos, genericos instanciados y variables de tipo (de la clase y de un metodo generico) a la izquierda
class Alfa { }

class Caja<T> {
    T dato;

    boolean m(T t, Caja<String> c, int[] numeros, Alfa[] alfas)
    {
        boolean r = null instanceof Alfa;
        r = numeros instanceof Object;
        r = alfas instanceof Object;
        r = c instanceof Object;
        r = t instanceof Alfa;
        r = dato instanceof String;
        return r;
    }

    <U> boolean n(U u)
    {
        return u instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
