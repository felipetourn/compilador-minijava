///[Error:return|15]
// super sobre un padre generico instanciado: el metodo heredado devuelve String y no conforma con int - ln: 15
class Caja<T> {
    T dato;

    T obtener()
    {
        return dato;
    }
}

class Texto extends Caja<String> {
    int m()
    {
        return super.obtener();
    }
}

class Init{
    static void main()
    { }
}
