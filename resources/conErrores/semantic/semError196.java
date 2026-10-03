///[Error:m|6]
// Dos metodos de interfaz con la misma clave y distinta firma

interface Iota {
    void m(int n);
    char m(int n);
}
