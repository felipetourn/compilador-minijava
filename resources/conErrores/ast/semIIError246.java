///[Error:Caja|6]
// En una clausula de herencia solo el tipo heredado puede omitir el argumento, no un argumento anidado - ln: 6
class Caja<T> {
}

class B1 extends Caja<Caja> {
}

class Init{
    static void main()
    { }
}
