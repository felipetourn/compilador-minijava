///[Error:instanceof|17]
// instanceof sobre el resultado de super: String y una clase propia no son convertibles - ln: 17
class Alfa { }

class Caja<T> {
    T dato;

    T obtener()
    {
        return dato;
    }
}

class Texto extends Caja<String> {
    boolean m()
    {
        return super.obtener() instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
