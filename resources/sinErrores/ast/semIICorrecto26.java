// Operador ternario: ramas iguales, conformidad en ambas direcciones, null con referencia, como argumento, condicion del if, asignacion, retorno, parentizado y encadenado
class A1 {
    int m1(boolean b, A1 a, B1 o)
    {
        int n = b ? 1 : 2;
        A1 x = b ? a : o;
        x = b ? o : a;
        x = b ? null : a;
        x = b ? a : null;
        String s = b ? "si" : "no";
        n = m2(b ? 3 : 4);
        if (b ? true : false) n = 5;
        var y = (b ? a : o).m2(n);
        n = n > 0 ? n : 0;
        return b ? n : 0;
    }

    int m2(int k)
    {
        return k;
    }
}

class B1 extends A1 { }

class Init{
    static void main()
    { }
}
