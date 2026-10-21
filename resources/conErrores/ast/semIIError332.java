///[Error:Caja|18]
// diamante como argumento de la llamada al constructor del padre: el destino fija String y el argumento no conforma - ln: 18
class Caja<T> {
    Caja(T x)
    {
    }
}

class Base {
    Base(Caja<String> c)
    {
    }
}

class Hija extends Base {
    Hija()
    {
        super(new Caja<>(5));
    }
}

class Init{
    static void main()
    { }
}
