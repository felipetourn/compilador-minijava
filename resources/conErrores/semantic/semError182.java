///[Error:Base|7]
// Una interfaz no generica no admite argumento en el extends

interface Base {
}

interface Hija extends Base<Object> {
}
