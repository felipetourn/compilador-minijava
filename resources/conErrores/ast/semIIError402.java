///[Error:items|10]
// Foreach sobre un atributo privado del padre accedido con super - ln: 10
class Padre {
    private Lista<String> items;
}

class Hija extends Padre {
    void m1()
    {
        for (var x : super.items) { }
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
