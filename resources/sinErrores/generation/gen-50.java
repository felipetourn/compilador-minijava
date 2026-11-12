///<a:true>&<b:false>&<c:true>&<d:true>&<e:false>&<f:true>&<g:false>&<h:true>&<i:false>&<j:true>&<k:true>&<l:false>&<m:true>&<n:false>&<o:true>&<p:false>&exitosamente
// Logro Instanceof E5: subclase directa e indirecta, clase hermana, superclase, interfaz implementada por un ancestro y extendida por otra interfaz, null, Object (tambien con null), String, arreglo contra Object, this, lambda contra su interfaz funcional y contra otra, y tipo estatico interfaz
interface Figura {
    int area();
}

interface Poligono extends Figura {
    int lados();
}

interface Op {
    int aplicar(int x);
}

class Alfa implements Poligono {
    int area()
    {
        return 1;
    }

    int lados()
    {
        return 4;
    }

    boolean esAlfa()
    {
        return this instanceof Alfa;
    }
}

class Beta extends Alfa {
}

class Gama extends Beta {
}

class Delta extends Alfa {
}

class Init {
    static void mostrar(String etiqueta, boolean b)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printB(b);
        System.printSln(">");
    }

    static void main()
    {
        Object o = new Gama();
        Init.mostrar("a", o instanceof Beta);
        Init.mostrar("b", o instanceof Delta);
        Init.mostrar("c", o instanceof Figura);
        Init.mostrar("d", o instanceof Poligono);
        Object n = null;
        Init.mostrar("e", n instanceof Alfa);
        Init.mostrar("f", o instanceof Object);
        Init.mostrar("g", n instanceof Object);
        Object s = "hola";
        Init.mostrar("h", s instanceof String);
        Init.mostrar("i", o instanceof String);
        int[] v = new int[3];
        Init.mostrar("j", v instanceof Object);
        Alfa a = new Delta();
        Init.mostrar("k", a.esAlfa());
        Alfa b = new Alfa();
        Init.mostrar("l", b instanceof Beta);
        Op f = x -> x + 1;
        Object lf = f;
        Init.mostrar("m", lf instanceof Op);
        Init.mostrar("n", lf instanceof Figura);
        Figura fi = new Gama();
        Init.mostrar("o", fi instanceof Beta);
        Init.mostrar("p", fi instanceof Delta);
    }
}
