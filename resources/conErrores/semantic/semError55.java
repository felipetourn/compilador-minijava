///[Error:U|8]
// Argumento generico anidado invalido

class Caja<T> {
}

class Lista<T> {
    Caja<Caja<U>> anidar() { }
}
