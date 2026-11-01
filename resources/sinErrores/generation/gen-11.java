///truefalse&falsetrue&7101&7202&exitosamente
// Operadores logicos con cortocircuito (con parentesis, porque los binarios no tienen precedencia): el lado derecho no se evalua cuando el izquierdo decide (con null daria error en ejecucion), y combinados en condiciones
class Nodo {
    int v;

    Nodo(int x)
    {
        v = x;
    }
}

class Init{
    static void main()
    {
        Nodo n = null;
        System.printB((n == null) || (n.v > 0));
        System.printBln((n != null) && (n.v > 0));
        var m = new Nodo(7);
        System.printB((m == null) || (m.v < 0));
        System.printBln((m != null) && (m.v > 0));
        var i = 0;
        var s = 0;
        while ((i < 10) && (s < 3))
        {
            s = s + 1;
            i = i + 1;
        }
        if ((i == 3) || (i == 99))
            debugPrint(7101);
        if (true && false || true)
            debugPrint(7202);
    }
}
