package org.example.data.repository

import org.example.data.database.DatabaseFactory.dbQuery
import org.example.data.database.UsersTable
import org.example.model.UserDto
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll

class UserRepositoryImpl {
    suspend fun findByUsername(username: String): ResultRow? = dbQuery {
        UsersTable.selectAll().where { UsersTable.username eq username }.singleOrNull()
    }

    suspend fun getUserProfile(userId: Int): UserDto? = dbQuery {
        UsersTable.selectAll().where { UsersTable.id eq userId }.singleOrNull()?.let {
            UserDto(it[UsersTable.id], it[UsersTable.username], it[UsersTable.role])
        }
    }
}