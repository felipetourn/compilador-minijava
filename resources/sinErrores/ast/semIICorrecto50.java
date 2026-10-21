// Super: llamada al constructor del padre (generico instanciado, Object implicito o por implements), acceso y llamada sobre el padre con sustitucion, en la inicializacion de un atributo, redefinicion que usa la version del padre, metodo estatico del padre dentro de una lambda, metodo generico del padre con inferencia, instanceof, for, ternario, arreglos y cadenas de herencia
interface Op {
    int aplicar(int n);
}

class Alfa { }

class Base<T> {
    T dato;
    int contador;
    int[] numeros;

    Base(T d)
    {
        dato = d;
    }

    Base()
    {
    }

    T obtener()
    {
        return dato;
    }

    static int doble(int n)
    {
        return n * 2;
    }

    <U> U id(U x)
    {
        return x;
    }
}

class Hija extends Base<String> {
    int extra = super.contador + 1;

    Hija(String s)
    {
        super(s);
        super.contador = 1;
    }

    Hija()
    {
        super();
    }

    String obtener()
    {
        return super.obtener();
    }

    void usar(boolean b)
    {
        String s = super.obtener();
        s = super.dato;
        super.dato = "nuevo";
        super.contador++;
        int n = Base.doble(super.contador);
        Op f = x -> super.doble(x);
        String t = super.id("hola");
        Alfa a = super.id(new Alfa());
        boolean r = super.obtener() instanceof String;
        r = super.dato instanceof Object;
        for (super.contador = 0; super.contador < 3; super.contador++) { }
        super.numeros = new int[]{ 1, 2 };
        n = super.numeros[0];
        var v = b ? super.obtener() : "otro";
        s = super.toString();
    }
}

class Nieta extends Hija {
    Nieta()
    {
        super();
    }

    void m()
    {
        String s = super.obtener();
        int c = super.contador;
        super.usar(true);
    }
}

class Simple {
    Simple()
    {
        super();
    }

    String m()
    {
        return super.toString();
    }
}

class Impl implements Op {
    Impl()
    {
        super();
    }

    int aplicar(int n)
    {
        return n;
    }

    String m()
    {
        return super.toString();
    }
}

class Init{
    static void main()
    { }
}
