///Caja.dato=1&Caja.n=2&Caja=2&Hija.dato=1&Hija.n=2&Hija.propio=3&Hija=3
// Atributos heredados de una clase generica instanciada: las copias tienen el offset del original
class Caja<T> {
    T dato;
    int n;
}

class Hija extends Caja<String> {
    int propio;
}

class Init{
    static void main()
    { }
}
