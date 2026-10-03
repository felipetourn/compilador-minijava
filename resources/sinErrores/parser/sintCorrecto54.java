///[SinErrores]
// La frontera entre idClase e idMetVar: la misma secuencia declara una variable, invoca un metodo
// estatico o crea un objeto segun lo que siga al identificador

class Alfa<T> {
    static Alfa<String> crear() { }
    static Alfa<String> crear(int n) { }
    T instancia;
    Alfa<T>[] vector;
    Alfa<T>[] generico;
    int[] numeros;

    Alfa() { }
    Alfa(T n) { }

    void metodo() { }
    void usar() {
        this.instancia = Alfa.crear();
        Alfa.crear();
        Alfa.crear().instancia = Alfa.crear();
        Alfa.crear().metodo();
        Alfa.crear(1).obtener();
        vector[0] = Alfa.crear();
        vector[0][0] = Alfa.crear();
        generico[0] = Alfa.crear();
        numeros[0] = 1;
        Alfa local;
        Alfa<String> local2;
        Alfa[] local3;
        Alfa<String>[] local4;
        local2 = Alfa.crear();
        local3 = new Alfa[]{ Alfa.crear() };
        local4 = new Alfa<String>[]{ Alfa.crear() };
    }
}
