///Tt.a/0=1&Tt.b/0=2&Tt.d/0=3&Tt#=4&Ss.a/0=1&Ss.b/0=2&Ss.extra/0=3&Ss#=4&Rr.comun/0=1&Rr.q/0=2&Rr#=3&Uu.a/0=1&Uu.d/0=3&Uu#=4&Ww.comun/0=1&Ww.q/0=2&Ww#=3
// Herencia multiple en la VT: d de Ll conflictua con a y b (va en 3); el orden de implements no cambia los offsets (Ss); comun declarado en Pp y en Qq es un solo selector con una sola entrada; Pp y Qq no conviven con Ii/Jj, asi que reusan los colores 1 y 2; la subclase Uu conserva el layout de Tt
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
    { }
}
