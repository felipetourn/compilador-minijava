///[Error:m|9]
// La genericidad no salva la falta de acceso: el metodo propio es generico y tiene la firma

interface Iota {
    <T> T m(T t);
}

class Alfa implements Iota {
    private <T> T m(T t) { }
}
