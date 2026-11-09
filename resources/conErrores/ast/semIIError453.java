///[Error:y|17]
// Supertipo minimo comun de los argumentos (Alfa) que no conforma con el destino Beta - ln: 17
class Alfa { }

class Beta extends Alfa { }

class Gamma extends Alfa { }

class Util {
    static <T> T elegir(T a, T b)
    {
        return a;
    }

    void m()
    {
        Beta y = elegir(new Beta(), new Gamma());
    }
}

class Init{
    static void main()
    { }
}
