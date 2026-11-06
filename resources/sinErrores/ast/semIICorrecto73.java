// Argumentos de tipo explicitos en la llamada, como en Java: encadenada (variable, this, creacion), estatica, con super, como sentencia, con dos argumentos de tipo, con un argumento mas general que el inferible, con el parametro de tipo de otro metodo y sobre un metodo no generico (se ignoran, como en Java)
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }

    static <T> T est(T x)
    {
        return x;
    }

    <T, U> U par(T a, U b)
    {
        return b;
    }

    String normal()
    {
        return "n";
    }

    <U> U reenviar(U u)
    {
        return this.<U>identidad(u);
    }
}

class Bb extends Aa {
    String probar()
    {
        return super.<String>identidad("s");
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        String s = a.<String>identidad("x");
        String t = Aa.<String>est("y");
        String u = new Aa().<String>identidad("z");
        a.<String>identidad("sentencia");
        Aa.<String>est("sentencia");
        Aa b = a.<String, Aa>par("p", a);
        Object o = a.<Object>identidad("general");
        String n = a.<Init>normal();
    }
}
