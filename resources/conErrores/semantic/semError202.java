///[Error:Alfa|12]
// Una interfaz con dos ancestros que exigen metodos incompatibles no se puede implementar

interface Izquierda {
    int valor(int n);
}

interface Derecha {
    char valor(int n);
}

class Alfa implements Izquierda, Derecha {
    int valor(int n) { }
}
