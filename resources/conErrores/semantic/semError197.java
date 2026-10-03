///[Error:Iota|7]
// La misma interfaz generica no puede aparecer dos veces en el implements

interface Iota<T> {
}

class Alfa implements Iota<String>, Iota<Object> {
}
