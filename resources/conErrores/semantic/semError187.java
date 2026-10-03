///[Error:m|10]
// La aridad manda: un metodo final no se puede esquivar declarando otra firma con la misma
// cantidad de parametros

class Padre {
    final void m(int n) { }
}

class Alfa extends Padre {
    void m(char c) { }
}
