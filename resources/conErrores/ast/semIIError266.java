///[Error:Caja|13]
// Diamante encadenado: el destino no se usa para inferir y no hay informacion - ln: 13
class Caja<T> {
    T obtener()
    {
        return null;
    }
}

class A1 {
    void m1()
    {
        String s = new Caja<>().obtener();
    }
}

class Init{
    static void main()
    { }
}
