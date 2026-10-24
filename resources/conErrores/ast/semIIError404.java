///[Error:envolver|11]
// Inferencia contradictoria en un metodo generico que retorna un generico anidado: el argumento da Alfa y el destino exige Beta - ln: 11
class A1 {
    static <U> Caja<Caja<U>> envolver(U x)
    {
        return null;
    }

    void m1()
    {
        Caja<Caja<Beta>> e = envolver(new Alfa());
    }
}

class Caja<T> {
}

class Alfa {
}

class Beta {
}

class Init{
    static void main()
    { }
}
