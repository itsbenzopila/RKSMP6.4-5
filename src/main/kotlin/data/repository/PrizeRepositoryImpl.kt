package org.example.data.repository

import org.example.data.database.*
import org.example.model.PrizeDto
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
import java.time.LocalDateTime

class PrizeRepositoryImpl {
    suspend fun getAllPrizes(): List<PrizeDto> = DatabaseFactory.dbQuery {
        PrizesTable.selectAll().map {
            PrizeDto(it[PrizesTable.id], it[PrizesTable.awardYear], it[PrizesTable.category], it[PrizesTable.motivation])
        }
    }

    suspend fun getFavoritePrizes(userId: Int): List<PrizeDto> = DatabaseFactory.dbQuery {
        (PrizesTable innerJoin UserPrizesTable)
            .selectAll().where { UserPrizesTable.userId eq userId }
            .map { PrizeDto(it[PrizesTable.id], it[PrizesTable.awardYear], it[PrizesTable.category]) }
    }

    suspend fun addFavorite(userId: Int, prizeId: String) = DatabaseFactory.dbQuery {
        UserPrizesTable.insert {
            it[this.userId] = userId
            it[this.prizeId] = prizeId
            it[addedAt] = LocalDateTime.now()
        }
    }

    suspend fun removeFavorite(userId: Int, prizeId: String) = DatabaseFactory.dbQuery {
        UserPrizesTable.deleteWhere {
            (UserPrizesTable.userId eq userId) and (UserPrizesTable.prizeId eq prizeId)
        }
    }
}