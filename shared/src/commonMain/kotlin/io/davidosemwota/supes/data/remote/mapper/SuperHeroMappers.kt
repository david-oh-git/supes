package io.davidosemwota.supes.data.remote.mapper

import io.davidosemwota.supes.data.remote.dto.AppearanceDto
import io.davidosemwota.supes.data.remote.dto.BiographyDto
import io.davidosemwota.supes.data.remote.dto.ConnectionsDto
import io.davidosemwota.supes.data.remote.dto.ImageDto
import io.davidosemwota.supes.data.remote.dto.PowerStatsDto
import io.davidosemwota.supes.data.remote.dto.SuperHeroDto
import io.davidosemwota.supes.data.remote.dto.WorkDto
import io.davidosemwota.supes.domain.models.Appearance
import io.davidosemwota.supes.domain.models.Biography
import io.davidosemwota.supes.domain.models.Connections
import io.davidosemwota.supes.domain.models.Image
import io.davidosemwota.supes.domain.models.PowerStats
import io.davidosemwota.supes.domain.models.SuperHero
import io.davidosemwota.supes.domain.models.Work

internal fun SuperHeroDto.toDomain(): SuperHero = SuperHero(
    id = id,
    name = name,
    powerStats = powerStats?.toDomain(),
    biography = biography?.toDomain(),
    appearance = appearance?.toDomain(),
    work = work?.toDomain(),
    connections = connections?.toDomain(),
    image = image?.toDomain(),
)

private fun PowerStatsDto.toDomain(): PowerStats = PowerStats(
    intelligence = intelligence,
    strength = strength,
    speed = speed,
    durability = durability,
    power = power,
    combat = combat,
)

private fun BiographyDto.toDomain(): Biography = Biography(
    fullName = fullName,
    alterEgos = alterEgos,
    aliases = aliases,
    placeOfBirth = placeOfBirth,
    firstAppearance = firstAppearance,
    publisher = publisher,
    alignment = alignment,
)

private fun AppearanceDto.toDomain(): Appearance = Appearance(
    gender = gender,
    race = race,
    height = height,
    weight = weight,
    eyeColor = eyeColor,
    hairColor = hairColor,
)

private fun WorkDto.toDomain(): Work = Work(
    occupation = occupation,
    base = base,
)

private fun ConnectionsDto.toDomain(): Connections = Connections(
    groupAffiliation = groupAffiliation,
    relatives = relatives,
)

private fun ImageDto.toDomain(): Image = Image(url = url)
