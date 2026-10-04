///[Error:a|6][Error:Alfa|7]
// Lo mismo con constructores: uno rechazado por un parametro repetido igual deja su aridad
// ocupada, asi que el siguiente es una declaracion repetida

class Alfa {
    Alfa(int a, int a) { }
    Alfa(int b, int c) { }
}
