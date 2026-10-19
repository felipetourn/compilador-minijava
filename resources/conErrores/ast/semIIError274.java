///[Error:Mixto|14]
// Diamante sin destino: una cota inferior que no conforma con la igualdad exigida por otro argumento - ln: 14
class Caja<T> { }

class Mixto<T> {
    Mixto(T a, Caja<T> b)
    {
    }
}

class A1 {
    void m1()
    {
        var m = new Mixto<>(new Object(), new Caja<String>());
    }
}

class Init{
    static void main()
    { }
}
