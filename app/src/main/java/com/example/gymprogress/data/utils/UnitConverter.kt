package com.example.gymprogress.data.utils

object UnitConverter {
    private const val  KG_TO_LBS_FACTOR = 2.20468
    private const val LBS_TO_KG_FACTOR = 0.45359237

    fun kgToLbs(kg: Double): Double{
        return kg * KG_TO_LBS_FACTOR
    }

    fun kgToLbsString(kg: Double, decimals: Int = 1): String{
        return String.format("%.${decimals}f", kgToLbs(kg))
    }
    fun lbsToKg(lbs: Double): Double{
        return lbs * LBS_TO_KG_FACTOR
    }
    fun lbsToKgString(lbs: Double, decimals: Int = 1): String {
        return "%.${decimals}f".format(lbsToKg(lbs))
    }
    fun convertWeight(value: Double, fromUnit: WeightUnit, toUnit: WeightUnit): Double {
        if (fromUnit == toUnit) return value
        return when (fromUnit) {
            WeightUnit.KG -> if (toUnit == WeightUnit.LBS) kgToLbs(value) else value
            WeightUnit.LBS -> if (toUnit == WeightUnit.KG) lbsToKg(value) else value
        }
    }
}
enum class WeightUnit(val displayName: String){
    KG("Kilogramos"),
    LBS("Libras")

}