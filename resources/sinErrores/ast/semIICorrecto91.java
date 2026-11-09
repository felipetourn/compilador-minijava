// Inferencia desde el supertipo instanciado del argumento, desde el parametro de la clase y metodo generico heredado de un padre instanciado
class Caja<E> {
    E valor;

    <U> U identidad(U u)
    {
        return u;
    }

    void m()
    {
        E w = identidad(valor);
    }
}

class CajaTexto extends Caja<String> { }

class Alfa {
    <T> T sacar(Caja<T> c)
    {
        return null;
    }

    void m()
    {
        String s = sacar(new CajaTexto());
        CajaTexto ct = new CajaTexto();
        Alfa a = ct.identidad(new Alfa());
    }
}

class Init{
    static void main()
    { }
}
