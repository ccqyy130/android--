package com.zjyc.cqs.core.datastore

import com.zjyc.cqs.core.database.dao.SessionDao
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本地模式：token 即 userId，存储在 Room session_table。
 * 保留原有接口签名，避免修改大量调用方。
 */
@Singleton
class TokenDataStore @Inject constructor(private val sessionDao: SessionDao) {
    fun saveToken(token: String) = runBlocking { sessionDao.save(com.zjyc.cqs.core.database.entity.SessionEntity(userId = token)) }
    fun getToken(): String? = runBlocking { sessionDao.getCurrent()?.userId }
    fun clearToken() = runBlocking { sessionDao.clear() }
}
