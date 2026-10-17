// Accesos encadenados a atributos: lectura y asignacion, this, cadenas largas, receptor llamada, heredados, genericos con sustitucion, length y receptor explicito en un metodo static
class A1 {
    int x;
    B1 b;

    A1 crear()
    {
        return this;
    }

    void m1(A1 a, C1 c, Caja<String> caja, int[] v)
    {
        int n = a.x;
        a.x = 3;
        this.x = n;
        a.b.y = a.b.y + 1;
        crear().x = 5;
        n = c.x;
        String s = caja.contenido;
        caja.contenido = "hola";
        n = v.length;
        var w = a.b;
    }

    static int m2(A1 a)
    {
        return a.x;
    }
}

class B1 {
    int y;
}

class C1 extends A1 { }

class Caja<T> {
    T contenido;

    T obtener()
    {
        return this.contenido;
    }
}

class Init{
    static void main()
    { }
}
