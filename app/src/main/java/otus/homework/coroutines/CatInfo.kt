package otus.homework.coroutines

data class CatInfo(
    val fact: String,
    val imageURL: String?
)

fun mapToCatInfo(fact: Fact, catImage: CatImage?): CatInfo {
    return CatInfo(
        fact = fact.fact,
        imageURL = catImage?.url
    )
}