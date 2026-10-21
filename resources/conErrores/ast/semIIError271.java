///[Error:Caja|8]
// Diamante en la inicializacion de un atributo sin informacion para inferir: el destino no es supertipo de la clase creada - ln: 8
class Caja<T> { }

class Otra<T> { }

class A1 {
    Otra<String> o = new Caja<>();
}

class Init{
    static void main()
    { }
}
