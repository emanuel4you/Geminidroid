/*
 * Copyright (C) 2017 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.ihad.geminidroid.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * The Room Magic is in this file, where you map a method call to an SQL query.
 *
 * When you are using complex data types, such as Date, you have to also supply type converters.
 * To keep this example basic, no types that require type converters are used.
 * See the documentation at
 * https://developer.android.com/topic/libraries/architecture/room.html#type-converters
 */

@Dao
interface DreamboxDao {

    // The flow always holds/caches latest version of data. Notifies its observers when the
    // data has changed.
    @Query("SELECT * FROM dreambox_table ORDER BY dreambox ASC")
    fun getDreamboxes(): Flow<List<Dreambox>>

    @Query("UPDATE dreambox_table SET target=:target")
    suspend fun noTargetToAll(target: Boolean=false)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(dreambox: Dreambox)

    @Update
    suspend fun update(dreambox: Dreambox)

    @Query("DELETE FROM dreambox_table WHERE id = :id")
    suspend fun deleteDreamboxById(id: Long)

    @Query("DELETE FROM dreambox_table")
    suspend fun deleteAll()
}
