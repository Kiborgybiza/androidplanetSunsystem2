package ru.example.planetcatalog.data.network

object PlanetNames {
    private val names = mapOf(
        1 to ("Mercury" to "Меркурий"),
        2 to ("Venus" to "Венера"),
        3 to ("Earth" to "Земля"),
        4 to ("Mars" to "Марс"),
        5 to ("Jupiter" to "Юпитер"),
        6 to ("Saturn" to "Сатурн"),
        7 to ("Uranus" to "Уран"),
        8 to ("Neptune" to "Нептун")
    )

    fun english(id: Int): String = names.getValue(id).first
    fun russian(id: Int): String = names.getValue(id).second
}
