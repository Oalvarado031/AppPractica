package ni.edu.uam.apppractica

sealed class Screen(val route: String) {
    object Inicio  : Screen("inicio")
    object Detalle : Screen("detalle")
    object Perfil  : Screen("perfil")
}