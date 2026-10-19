///[Error:->|14]
// Diamante en el cuerpo de una lambda cuyo tipo inferido no conforma con el retorno del metodo funcional - ln: 14
class Caja<T> { }

class Otra<T> { }

interface Fabrica {
    Otra<String> crear();
}

class A1 {
    void m1()
    {
        Fabrica f = () -> new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
