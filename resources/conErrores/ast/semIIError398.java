///[Error:Lista|6]
// Inicializacion del for clasico con var y un diamante sin informacion para inferir - ln: 6
class A1 {
    void m1()
    {
        for (var c = new Lista<>(); ; ) { }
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
