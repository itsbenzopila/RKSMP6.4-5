package org.example.data.database

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object UsersTable : Table("users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 50).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 20).default("user")
    override val primaryKey = PrimaryKey(id)
}

object PrizesTable : Table("prizes") {
    val id = varchar("id", 50) // Например: "2023_physics"
    val awardYear = varchar("award_year", 4)
    val category = varchar("category", 50)
    val fullName = varchar("full_name", 255).nullable()
    val motivation = text("motivation").nullable()
    override val primaryKey = PrimaryKey(id)
}

object LaureatesTable : Table("laureates") {
    val id = varchar("id", 50)
    val prizeId = reference("prize_id", PrizesTable.id)
    val fullName = varchar("full_name", 255)
    val motivation = text("motivation").nullable()
    override val primaryKey = PrimaryKey(id)
}

object UserPrizesTable : Table("user_prizes") {
    val userId = reference("user_id", UsersTable.id)
    val prizeId = reference("prize_id", PrizesTable.id)
    val addedAt = datetime("added_at")
    override val primaryKey = PrimaryKey(userId, prizeId)
}