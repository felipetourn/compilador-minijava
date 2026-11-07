///<Ab>&<AB>&<Foo>&<NameFoo>&<foo:1>&<fOO:2>&<Lambda_1>&<Lambda>&<7>&exitosamente
// Etiquetas que la CeIVM no distingue: clases que solo difieren en mayusculas (Ab y AB, con sus VT, nombres y constructores), una clase cuyo nombre empieza con el prefijo de otra etiqueta (NameFoo y el puntero al nombre de Foo), metodos que solo difieren en mayusculas en la misma clase (foo y fOO) y una clase Lambda_1 en un programa con una lambda
interface Funcion {
    int aplicar(int x);
}

class Ab {
}

class AB {
}

class Foo {
}

class NameFoo {
}

class Lambda_1 {
}

class Init {
    int foo()
    {
        return 1;
    }

    int fOO()
    {
        return 2;
    }

    static void mostrar(String s)
    {
        System.printS("<");
        System.printS(s);
        System.printSln(">");
    }

    static void main()
    {
        Init.mostrar(new Ab().toString());
        Init.mostrar(new AB().toString());
        Init.mostrar(new Foo().toString());
        Init.mostrar(new NameFoo().toString());
        Init i = new Init();
        Init.mostrar("foo:" + i.foo());
        Init.mostrar("fOO:" + i.fOO());
        Init.mostrar(new Lambda_1().toString());
        Funcion f = x -> x + 1;
        Init.mostrar(f.toString());
        Init.mostrar("" + f.aplicar(6));
    }
}
