///9941&9942&9943&9944&9945&9946&9947&exitosamente
// Logro Postfijos E5: el prefijo de un postfijo se evalua una sola vez (llamada con efectos antes del atributo, indice con efectos, v[i++]++); el postfijo devuelve el valor viejo; atributo encadenado, super.x++, this.x++, atributo implicito, parametro y local, con ++ y --; postfijo como sentencia en la actualizacion y el cuerpo de un for
class Traza {
    int n;

    Traza()
    {
        n = 0;
    }

    int marca(int k)
    {
        n = (n * 10) + k;
        return k;
    }
}

class Caja {
    int x;

    Caja(int v)
    {
        x = v;
    }
}

class Fabrica {
    Traza t;
    Caja guardada;

    Fabrica()
    {
        t = new Traza();
        guardada = new Caja(5);
    }

    Caja dar()
    {
        t.marca(1);
        return guardada;
    }
}

class Nodo {
    Caja c;

    Nodo(int v)
    {
        c = new Caja(v);
    }
}

class Base {
    int b;

    Base()
    {
        b = 10;
    }
}

class Hija extends Base {
    int h;

    Hija()
    {
        super();
        h = 20;
    }

    int probar()
    {
        var r1 = super.b++;
        var r2 = this.h++;
        var r3 = h--;
        return ((r1 == 10) && (b == 11) && (r2 == 20) && (r3 == 21) && (h == 20)) ? 9945 : 1;
    }
}

class Init{
    static int cuenta(int p)
    {
        var l = 5;
        var a1 = p++;
        var a2 = l--;
        return ((a1 == 3) && (p == 4) && (a2 == 5) && (l == 4)) ? 9946 : 1;
    }

    static void main()
    {
        var fa = new Fabrica();
        var viejo = fa.dar().x++;
        debugPrint(((fa.t.n == 1) && (viejo == 5) && (fa.guardada.x == 6)) ? 9941 : 1);
        var v = new int[3];
        v[1] = 7;
        var tr = new Traza();
        var w = v[tr.marca(1)]++;
        debugPrint(((tr.n == 1) && (w == 7) && (v[1] == 8)) ? 9942 : 1);
        var i = 0;
        var a = new int[2];
        a[0] = 3;
        a[1] = 9;
        var r = a[i++]++;
        debugPrint(((i == 1) && (r == 3) && (a[0] == 4) && (a[1] == 9)) ? 9943 : 1);
        var nd = new Nodo(30);
        var r4 = nd.c.x--;
        debugPrint(((r4 == 30) && (nd.c.x == 29)) ? 9944 : 1);
        debugPrint(new Hija().probar());
        debugPrint(Init.cuenta(3));
        var k = 0;
        for (var j = 0; j < 5; j++) k++;
        debugPrint(k + 9942);
    }
}
