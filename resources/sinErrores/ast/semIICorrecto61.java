// Super con coercion de int a float en los argumentos del constructor del padre y foreach sobre un atributo publico del padre accedido con super
class Padre {
    Lista<String> items;

    Padre(float x)
    {
    }
}

class Hija extends Padre {
    Hija()
    {
        super(1);
    }

    void m1()
    {
        for (var x : super.items) { }
        for (Object o : super.items) { }
    }
}

class Lista<E> implements MiniIterable<E> {
    void start() { }

    E next()
    {
        return null;
    }

    boolean hasNext()
    {
        return false;
    }
}

class Init{
    static void main()
    { }
}
