///[Error:Nada|12][Error:Caja|13][Error:instanceof|14][Error:instanceof|15][Error:instanceof|16][Error:instanceof|17]
// Instanceof: tipo no declarado, tipo generico, primitivo a la izquierda, clases no relacionadas, clase final contra interfaz y arreglo contra una clase
interface Forma { }

final class Hoja { }

class Caja<T> { }

class Alfa {
    void m(Object o, String s, Hoja h, int[] v, int n)
    {
        boolean r = o instanceof Nada;
        r = o instanceof Caja;
        r = n instanceof Alfa;
        r = s instanceof Alfa;
        r = h instanceof Forma;
        r = v instanceof Alfa;
        r = o instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
