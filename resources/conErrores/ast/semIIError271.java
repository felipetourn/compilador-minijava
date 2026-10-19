///[Error:o|8]
// Diamante en la inicializacion de un atributo cuyo tipo inferido no conforma - ln: 8
class Caja<T> { }

class Otra<T> { }

class A1 {
    Otra<String> o = new Caja<>();
}

class Init{
    static void main()
    { }
}
