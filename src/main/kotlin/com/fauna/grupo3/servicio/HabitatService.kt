package com.fauna.grupo3.servicio

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Habitat
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Habitat
import com.fauna.grupo3.modelo.PdfAnimalEnHabitat
import com.fauna.grupo3.repositorio.HabitatRepository
import org.springframework.stereotype.Service

@Service
class HabitatService(private val habitatRepository: HabitatRepository) {

    fun listar(): MutableList<Habitat?> = habitatRepository.leerTodosHabitats()

    fun buscar(id: Int): Habitat? = habitatRepository.buscarPorID(id)

    fun guardar(habitat: Habitat) {
        if (habitat.id_habitat == 0) {
            habitatRepository.crear(habitat)
        } else {
            habitatRepository.actualizar(habitat)
        }
    }

    fun borrar(id: Int) {
        habitatRepository.borrarPorId(id)
    }
    fun obtenerAnimalesDeUnHabitat(idHabitat: Int): List<PdfAnimalEnHabitat> {
        return habitatRepository.obtenerAnimalesHabitat(idHabitat)
    }
    fun leerTodosHabitats(): List<Habitat> {
        return habitatRepository.leerTodosHabitats().filterNotNull()
    }
}