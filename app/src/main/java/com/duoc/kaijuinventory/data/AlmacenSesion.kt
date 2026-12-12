package com.duoc.kaijuinventory.data

import com.duoc.kaijuinventory.model.Usuario
import kotlinx.coroutines.flow.Flow

// Dónde se guarda la sesión. En la app es SesionDataStore (DataStore del teléfono);
// en las pruebas unitarias se usa una versión en memoria.
interface AlmacenSesion {
    val usuario: Flow<Usuario?>
    suspend fun guardar(usuario: Usuario)
    suspend fun cerrar()
}
