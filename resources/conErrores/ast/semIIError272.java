///[Error:Caja|14]
// Diamante en el cuerpo de una lambda sin informacion para inferir: el retorno del metodo funcional no es supertipo de la clase creada - ln: 14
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
