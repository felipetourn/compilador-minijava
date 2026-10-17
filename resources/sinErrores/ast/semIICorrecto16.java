// this: tipo de la clase actual con su parametro generico, en metodos de instancia y constructores, con herencia y parentesis
class Caja<T> {
    void m1()
    {
        Caja<T> c = this;
        Object o = this;
        var d = this;
        c = d;
        boolean b = this == c;
    }

    Caja()
    {
        Caja<T> c = this;
    }
}

class A1 { }

class B1 extends A1 {
    void m1()
    {
        A1 a = this;
        B1 b = (this);
    }
}

class Init{
    static void main()
    { }
}
