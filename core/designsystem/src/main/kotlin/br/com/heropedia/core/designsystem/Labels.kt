package br.com.heropedia.core.designsystem

import androidx.annotation.StringRes
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.WorkType

@get:StringRes
val Alignment.label: Int
    get() = when (this) {
        Alignment.HERO -> R.string.alignment_hero
        Alignment.VILLAIN -> R.string.alignment_villain
        Alignment.NEUTRAL -> R.string.alignment_neutral
    }

@get:StringRes
val Attribute.label: Int
    get() = when (this) {
        Attribute.INTELLIGENCE -> R.string.intelligence
        Attribute.STRENGTH -> R.string.strength
        Attribute.SPEED -> R.string.speed
        Attribute.DURABILITY -> R.string.durability
        Attribute.POWER -> R.string.power
        Attribute.COMBAT -> R.string.combat
    }

@get:StringRes
val WorkType.label: Int
    get() = when (this) {
        WorkType.FILM -> R.string.type_film
        WorkType.SERIES -> R.string.type_series
        WorkType.GAME -> R.string.type_game
        WorkType.COMIC -> R.string.type_comic
    }

@get:StringRes
val WorkType.pluralLabel: Int
    get() = when (this) {
        WorkType.FILM -> R.string.works_films
        WorkType.SERIES -> R.string.works_series
        WorkType.GAME -> R.string.works_games
        WorkType.COMIC -> R.string.works_comics
    }

/** "Já vi", "Já joguei" ou "Já li". */
@get:StringRes
val WorkType.doneLabel: Int
    get() = when (this) {
        WorkType.FILM, WorkType.SERIES -> R.string.mark_film
        WorkType.GAME -> R.string.mark_game
        WorkType.COMIC -> R.string.mark_comic
    }
