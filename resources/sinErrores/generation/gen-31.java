///9951&9952&9953&9955&9954&9956&9961&9957&9960&9958&9959&9962&9963&9964&exitosamente
// Logro Herencia Multiple E5: interfaz que extiende dos interfaces, clase que implementa dos interfaces en otro orden, dos interfaces que declaran el mismo metodo (una sola entrada en la VT), interfaz que extiende a ambas (diamante), subclase que redefine un metodo de interfaz, y asignacion de una referencia de una interfaz hija a una variable de la interfaz padre
interface Ii {
    int a();
}

interface Jj {
    int b();
}

interface Ll extends Ii, Jj {
    int d();
}

interface Pp {
    int comun();
}

interface Qq {
    int comun();
    int q();
}

interface Vv extends Pp, Qq {
}

class Tt implements Ll {
    int a()
    {
        return 9951;
    }

    int b()
    {
        return 9952;
    }

    int d()
    {
        return 9953;
    }
}

class Ss implements Jj, Ii {
    int b()
    {
        return 9954;
    }

    int a()
    {
        return 9955;
    }

    int extra()
    {
        return 9956;
    }
}

class Rr implements Pp, Qq {
    int comun()
    {
        return 9957;
    }

    int q()
    {
        return 9958;
    }
}

class Uu extends Tt {
    int d()
    {
        return 9959;
    }
}

class Ww implements Vv {
    int comun()
    {
        return 9963;
    }

    int q()
    {
        return 9964;
    }
}

class Init{
    static void main()
    {
        Ll l = new Tt();
        debugPrint(l.a());
        debugPrint(l.b());
        debugPrint(l.d());
        Ii i = new Ss();
        debugPrint(i.a());
        Jj j = new Ss();
        debugPrint(j.b());
        var s = new Ss();
        debugPrint(s.extra());
        Jj j2 = new Tt();
        debugPrint(j2.b() + 9);
        Pp p = new Rr();
        debugPrint(p.comun());
        Qq q = new Rr();
        debugPrint(q.comun() + 3);
        debugPrint(q.q());
        Ll l2 = new Uu();
        debugPrint(l2.d());
        Ii i3 = l2;
        debugPrint(i3.a() + 11);
        Vv v = new Ww();
        debugPrint(v.comun());
        debugPrint(v.q());
    }
}
