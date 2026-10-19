///[Error:Caja|8]
// instanceof con una clase generica a la derecha - ln: 8
class Caja<T> { }

class Alfa {
    boolean m(Object o)
    {
        return o instanceof Caja;
    }
}

class Init{
    static void main()
    { }
}
