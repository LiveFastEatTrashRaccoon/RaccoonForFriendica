package com.livefast.eattrash.raccoonforfriendica.domain.content.repository

import com.livefast.eattrash.raccoonforfriendica.core.persistence.dao.UserRateLimitDao
import com.livefast.eattrash.raccoonforfriendica.core.persistence.entities.UserRateLimitEntity
import com.livefast.eattrash.raccoonforfriendica.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforfriendica.domain.content.data.UserRateLimitModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.utils.io.CancellationException

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultUserRateLimitRepository(private val userRateLimitDao: UserRateLimitDao) : UserRateLimitRepository {
    override suspend fun getAll(accountId: Long): List<UserRateLimitModel> = safeCallSuspend {
        userRateLimitDao.getAll(accountId).map { it.toModel() }
    }.orEmpty()

    override suspend fun getBy(handle: String, accountId: Long): UserRateLimitModel? = safeCallSuspend {
        userRateLimitDao
            .getBy(
                accountId = accountId,
                handle = handle,
            )?.toModel()
    }

    override suspend fun create(model: UserRateLimitModel): UserRateLimitModel? = safeCallSuspend {
        userRateLimitDao.insert(model.toEntity())
        getBy(handle = model.handle, accountId = model.accountId)
    }

    override suspend fun update(model: UserRateLimitModel): UserRateLimitModel? = safeCallSuspend {
        userRateLimitDao.update(model.toEntity())
        getBy(handle = model.handle, accountId = model.accountId)
    }

    override suspend fun delete(id: Long): Boolean = safeCallSuspend {
        val entity = UserRateLimitEntity(id = id, userHandle = "")
        userRateLimitDao.delete(entity)
        true
    } ?: false
}

private fun UserRateLimitEntity.toModel() = UserRateLimitModel(
    id = id,
    handle = userHandle,
    rate = rate,
    accountId = accountId,
)

private fun UserRateLimitModel.toEntity() = UserRateLimitEntity(
    id = id,
    userHandle = handle,
    rate = rate,
    accountId = accountId,
)
