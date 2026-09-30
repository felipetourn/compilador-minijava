///[SinErrores]
// Una sola asignacion por expresion: lo que sigue a un = no admite otra
// asignacion salvo entre parentesis, igual que en la gramatica original.
// Donde se espera una expresion completa sigue valiendo una asignacion.
// El cuerpo de una lambda es una expresion completa.

class Asignaciones {
    int a = 1;
    int b = c ? 1 : 2;
    Funcion f = x -> x + 1;

    void entreParentesis() {
        a = (b = c);
        var x = (y = 10);
        int z = (a = b), w = (c = d);
        x = (y = (z = 1));
    }

    void expresionCompleta() {
        m(a = b);
        m(a = b, c = d);
        arreglo[i = 0] = 1;
        var arr = new int[n = 3];
        if (a = b) ;
        while (a = b) ;
        for (a = 0; a = b; a = c) ;
        return a = b;
    }

    void ternarios() {
        x = c ? a : b;
        x = (edad >= 18) ? true : false;
        var t = c ? a : d ? e : f;
        int u = c ? a ? b : d : e;
        x = c ? (a = 1) : (b = 2);
        c ? a : b;
    }

    void lambdas() {
        f = x -> y = x;
        f = x -> x.campo = 1;
        f = (x, y) -> x;
        f = () -> 1;
        var g = x -> y -> y = x;
        Funcion h = c ? x -> x : y -> y;
        f = x -> c ? (y = 1) : (y = 2);
        m(x -> y = x);
    }

    void declaraciones() {
        var v = a;
        int i = a + b, j, k = c ? 1 : 2;
        Clase1<T> l = new Clase1<>(), n = m();
        for (var e = 0; e < 10; e++) ;
        for (int e = a ? 1 : 2; ; ) ;
        for (var e : lista) ;
    }
}

interface Funcion {
}