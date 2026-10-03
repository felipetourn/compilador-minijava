///[Error:Hija|7]
// Una clase que implementa una interfaz sellada y no aporta modificador queda incompleta

sealed interface Sello permits Hija {
}

class Hija implements Sello {
}
