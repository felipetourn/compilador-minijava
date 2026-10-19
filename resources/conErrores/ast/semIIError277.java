///[Error:o|13]
// Diamante sin destino: un argumento arreglo exige igualdad (arreglos invariantes) y Arreglo<String> no conforma con Arreglo<Object> - ln: 13
class Arreglo<T> {
    Arreglo(T[] xs)
    {
    }
}

class A1 {
    void m1()
    {
        var a = new Arreglo<>(new String[3]);
        Arreglo<Object> o = a;
    }
}

class Init{
    static void main()
    { }
}
