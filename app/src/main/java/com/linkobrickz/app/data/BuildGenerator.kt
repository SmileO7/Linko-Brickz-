package com.linkobrickz.app.data

/** Die Formen, die der Generator bauen kann. */
enum class Shape(val label: String) { Tower("Turm"), Wall("Mauer"), Pyramid("Pyramide") }

/** Ein Stein im Plan. `x`/`y` in Noppen von oben gesehen, die Schicht ergibt sich aus der Liste. */
data class Piece(
    val x: Int, val y: Int, val width: Int, val depth: Int,
    val colorName: String, val plate: Boolean
) {
    val label: String
        get() = "${if (plate) "Plate" else "Brick"} ${minOf(width, depth)} x ${maxOf(width, depth)}"
}

private const val MAX_LAYERS = 12
private const val MAX_LENGTH = 12
private val PLAIN_PART = Regex("(Brick|Plate) (\\d+) x (\\d+)")

private data class Size(val plate: Boolean, val short: Int, val long: Int)

/** Die noch freien Teile: je Größe eine Liste mit der Farbe jedes einzelnen Steins. */
private class Stock(private val colors: Map<Size, ArrayDeque<String>>) {
    fun count(size: Size) = colors[size]?.size ?: 0

    fun take(x: Int, y: Int, width: Int, depth: Int, plate: Boolean) = Piece(
        x, y, width, depth,
        colors.getValue(Size(plate, minOf(width, depth), maxOf(width, depth))).removeFirst(),
        plate
    )
}

private fun stockOf(items: List<InventoryItem>): Stock {
    val colors = mutableMapOf<Size, ArrayDeque<String>>()
    for (item in items) {
        val match = PLAIN_PART.matchEntire(item.name) ?: continue
        val (kind, a, b) = match.destructured
        val size = Size(kind == "Plate", minOf(a.toInt(), b.toInt()), maxOf(a.toInt(), b.toInt()))
        val list = colors.getOrPut(size) { ArrayDeque() }
        repeat(item.quantity.coerceIn(0, 200)) { list.add(item.colorName) }
    }
    return Stock(colors)
}

private fun studs(plan: List<List<Piece>>) = plan.sumOf { layer -> layer.sumOf { it.width * it.depth } }

/** Die größte Form, die die Teile hergeben, als Schichten von unten nach oben. Sonst `null`. */
fun buildPlan(shape: Shape, items: List<InventoryItem>): List<List<Piece>>? {
    val plans = when (shape) {
        Shape.Tower -> listOf(4 to 2, 2 to 2, 4 to 1, 2 to 1).map { (w, d) -> tower(stockOf(items), w, d) }
        Shape.Wall -> (4..MAX_LENGTH).flatMap { length ->
            listOf(2, 1).map { depth -> rows(stockOf(items), depth, List(MAX_LAYERS) { length }) }
        }
        Shape.Pyramid -> (4..MAX_LENGTH).flatMap { base ->
            val lengths = generateSequence(base) { it - 2 }.takeWhile { it >= 2 }.toList()
            // Nur vollständige Pyramiden zählen.
            listOf(2, 1).map { depth ->
                rows(stockOf(items), depth, lengths).takeIf { it.size == lengths.size }.orEmpty()
            }
        }
    }
    // Bei Gleichstand gewinnt der erste, also die breitere Grundfläche.
    return plans.filter { it.size >= 2 }.maxByOrNull(::studs)
}

// ---- Turm: jede Schicht füllt dieselbe Grundfläche ----

private data class Spot(val x: Int, val y: Int, val width: Int, val depth: Int)

private fun layouts(width: Int, depth: Int): List<List<Spot>> = buildList {
    add(listOf(Spot(0, 0, width, depth)))
    if (depth == 2) add(listOf(Spot(0, 0, width, 1), Spot(0, 1, width, 1)))
    if (width == 4 || (width == 2 && depth == 2)) {
        add(listOf(Spot(0, 0, width / 2, depth), Spot(width / 2, 0, width / 2, depth)))
    }
}

/** Fugen einer Schicht. Liegen sie zweimal übereinander, entstehen lose Säulen. */
private fun seams(layout: List<Spot>): Set<String> =
    layout.flatMap { listOfNotNull(it.x.takeIf { x -> x > 0 }?.let { x -> "x$x" }, it.y.takeIf { y -> y > 0 }?.let { y -> "y$y" }) }
        .toSet()

private fun tower(stock: Stock, width: Int, depth: Int): List<List<Piece>> {
    val plan = mutableListOf<List<Piece>>()
    var below = emptySet<String>()
    while (plan.size < MAX_LAYERS) {
        val (layout, plate) = listOf(false, true).firstNotNullOfOrNull { plate ->
            layouts(width, depth).firstOrNull { layout ->
                seams(layout).none { it in below } &&
                    layout.groupBy { Size(plate, minOf(it.width, it.depth), maxOf(it.width, it.depth)) }
                        .all { (size, spots) -> stock.count(size) >= spots.size }
            }?.let { it to plate }
        } ?: break
        plan.add(layout.map { stock.take(it.x, it.y, it.width, it.depth, plate) })
        below = seams(layout)
    }
    return plan
}

// ---- Mauer und Pyramide: Reihen mit versetzten Fugen ----

private fun rows(stock: Stock, depth: Int, lengths: List<Int>): List<List<Piece>> {
    val plan = mutableListOf<List<Piece>>()
    var below = emptySet<Int>()
    for (length in lengths) {
        val start = (lengths.first() - length) / 2
        val (parts, plate) = listOf(false, true).firstNotNullOfOrNull { plate ->
            row(stock, Size(plate, depth, 0), start, start + length, below, mutableMapOf())
                ?.let { it to plate }
        } ?: break
        var x = start
        plan.add(parts.map { long -> stock.take(x, 0, long, depth, plate).also { x += long } })
        below = parts.runningFold(start) { position, long -> position + long }.drop(1).dropLast(1).toSet()
    }
    return plan
}

/** Längen, die die Reihe von `from` bis `to` genau füllen, ohne Fuge über einer Fuge. */
private fun row(
    stock: Stock, kind: Size, from: Int, to: Int,
    below: Set<Int>, used: MutableMap<Int, Int>
): List<Int>? {
    if (from == to) return emptyList()
    for (long in (to - from) downTo kind.short) {
        val end = from + long
        if (end < to && end in below) continue
        val taken = used[long] ?: 0
        if (stock.count(kind.copy(long = long)) <= taken) continue
        used[long] = taken + 1
        val rest = row(stock, kind, end, to, below, used)
        used[long] = taken
        if (rest != null) return listOf(long) + rest
    }
    return null
}
