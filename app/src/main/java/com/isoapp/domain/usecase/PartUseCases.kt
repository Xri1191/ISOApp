package com.isoapp.domain.usecase

import com.isoapp.domain.model.Part
import com.isoapp.data.repository.PartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

class GetPartsUseCase @Inject constructor(
    private val repository: PartRepository
) {
    operator fun invoke(): Flow<List<Part>> = repository.parts
}

class GetPartByIdUseCase @Inject constructor(
    private val repository: PartRepository
) {
    suspend operator fun invoke(id: String): Part? = repository.getPartById(id)
}

class SavePartUseCase @Inject constructor(
    private val repository: PartRepository
) {
    /**
     * Implementiert die erweiterte LBB-Norm Validierung basierend auf den finalen Spezifikationen.
     * Prüft DN/PN Kombinationen für die Materialien "Stahl" und "Edelstahl".
     */
    private fun isValidLbbNorm(part: Part): ValidationResult {
        // Hardcoded, erweiterte Regelwerk-Map (Material -> Liste von (DN-Bereich, Liste von zulässigen PN-Werten))
        val normRules = mapOf(
            "Stahl" to listOf(
                Pair(15..50, listOf(16, 25, 40)),
                Pair(65..150, listOf(10, 16, 25)),
                Pair(200..400, listOf(6, 10, 16)),
                Pair(450..600, listOf(6, 10))
            ),
            "Edelstahl" to listOf(
                Pair(15..100, listOf(25, 40)),
                Pair(150..300, listOf(16, 25))
            )
        )

        val materialRules = normRules[part.material]
            ?: return ValidationResult.Invalid("Material '${part.material}' ist nicht im definierten Regelwerk enthalten.")

        val (dn, pn) = try {
            val jsonObject = Json.parseToJsonElement(part.parameters).jsonObject
            Pair(jsonObject["DN"]!!.jsonPrimitive.int, jsonObject["PN"]!!.jsonPrimitive.int)
        } catch (e: Exception) {
            return ValidationResult.Invalid("Fehler beim Parsen der Bauteilparameter (DN/PN). Erwartetes Format: {\"DN\": 100, \"PN\": 16}")
        }

        val allowedPns = materialRules.find { (range, _) ->
            dn in range
        }?.second

        return when {
            allowedPns == null -> ValidationResult.Invalid("DN $dn liegt für Material '${part.material}' außerhalb des definierten Normbereichs.")
            !allowedPns.contains(pn) -> ValidationResult.Invalid("Für Material '${part.material}' und DN $dn ist PN $pn nicht zulässig. Erlaubt sind: ${allowedPns.joinToString(", ")}")
            else -> ValidationResult.Valid
        }
    }

    suspend operator fun invoke(part: Part): ValidationResult {
        val validationResult = isValidLbbNorm(part)

        if (validationResult is ValidationResult.Valid) {
            repository.savePart(part)
        }

        return validationResult
    }
}

class ImportPartsFromJsonUseCase @Inject constructor(
    private val repository: PartRepository
) {
    suspend operator fun invoke(json: String): Int = repository.importPartsFromJson(json)
}
