///[Error:obtener|9]
// La signatura no coincide luego de instanciar el generico

interface Contrato<T> {
    T obtener();
}

class Alfa implements Contrato<String> {
    Object obtener() { }
}
