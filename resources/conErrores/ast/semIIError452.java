///[Error:->|13]
// Lambda sobre una interfaz que extiende una generica instanciada: el cuerpo int no conforma con String - ln: 13
interface Funcion<T> {
    T aplicar(T x);
}

interface FuncionTexto extends Funcion<String> { }

class Alfa {
    void m()
    {
        FuncionTexto f = x -> x + "a";
        FuncionTexto g = x -> 1;
    }
}

class Init{
    static void main()
    { }
}
