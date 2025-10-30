package com.isoapp.data.initializer

import com.isoapp.domain.model.Part
import com.isoapp.data.repository.PartRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultPartsInitializer @Inject constructor(
    private val partRepository: PartRepository
) {
    fun initialize() {
        CoroutineScope(Dispatchers.IO).launch {
            partRepository.parts.collect {
                if (it.isEmpty()) {
                    addDefaultParts()
                }
            }
        }
    }

    private suspend fun addDefaultParts() {
        val defaultParts = listOf(
            Part("pipe_100", "Rohr DN100", "Standardrohr 1m", "{}", "{}", "pipe_sym", "Stahl"),
            Part("elbow_90_100", "Bogen 90° DN100", "Standardbogen", "{}", "{}", "elbow_sym", "Stahl"),
            Part("reducer_100_50", "Reduzierung 100/50", "Konische Reduzierung", "{}", "{}", "reducer_sym", "Stahl"),
            Part("flange_100", "Flansch DN100", "Flanschverbindung", "{}", "{}", "flange_sym", "Stahl"),
            Part("valve_100", "Ventil DN100", "Absperrventil", "{}", "{}", "valve_sym", "Stahl")
        )

        defaultParts.forEach { partRepository.savePart(it) }
    }
}
