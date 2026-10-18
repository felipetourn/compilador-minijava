///[Error:Caja|7]
// Tipo generico sin argumento usado como argumento de otro tipo generico - ln: 7
class Caja<T> {
}

class A1 {
    Caja<Caja> cc;
}

class Init{
    static void main()
    { }
}
