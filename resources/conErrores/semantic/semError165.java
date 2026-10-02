///[Error:Sub|7]
// Una interfaz que extiende una interfaz sellada debe ser sealed o non-sealed

sealed interface Forma permits Sub {
}

interface Sub extends Forma {
}
