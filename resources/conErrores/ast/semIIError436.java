///[Error:return|6]
// Metodo generico en una clase generica: un valor del parametro del metodo no conforma con el parametro de la clase - ln: 6
class Caja<T> {
    <U> T convertir(U u)
    {
        return u;
    }
}

class Init{
    static void main()
    { }
}
