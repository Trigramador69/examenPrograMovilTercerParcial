package com.myapplication.app.features.dollar.data.datasource

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.myapplication.app.features.dollar.domain.model.DollarModel
import com.myapplication.app.features.dollar.domain.model.TYPE
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class DollarTag(val tag: String) {
    OFFICIAL("dollarOfficial"), PARALLEL("dollarParallel"), USDC("usdc"), USDT("usdt")
}

class RealTimeRemoteDataSource {

    fun getDollarUpdates(): Flow<DollarModel> = callbackFlow {
    val callback = object : ValueEventListener {
            override fun onCancelled(p0: DatabaseError) {
                Log.e("RealTimeRemote", "Official listener cancelled: ${p0.message}")
                close(p0.toException())
            }
            override fun onDataChange(p0: DataSnapshot) {
                Log.d("RealTimeRemote", "Official snapshot: ${p0.value}")
                val model = p0.toDollarModel(TYPE.OFFICIAL)
                if (model != null) trySend(model) else Log.w("RealTimeRemote", "Official snapshot could not be parsed")
            }
        }

        val database = Firebase.database
    val myRef = database.getReference("dollar").child(DollarTag.OFFICIAL.tag)
    Log.d("RealTimeRemote", "Listening ref: ${myRef.toString()}")
        myRef.addListenerForSingleValueEvent(callback)
        myRef.addValueEventListener(callback)

        awaitClose {
            myRef.removeEventListener(callback)
        }
    }

    fun getDollarParallelUpdates(): Flow<DollarModel> = callbackFlow {
        val callback = object : ValueEventListener {
            override fun onCancelled(p0: DatabaseError) {
                Log.e("RealTimeRemote", "Parallel listener cancelled: ${p0.message}")
                close(p0.toException())
            }
            override fun onDataChange(p0: DataSnapshot) {
                Log.d("RealTimeRemote", "Parallel snapshot: ${p0.value}")
                val model = p0.toDollarModel(TYPE.PARALLEL)
                if (model != null) trySend(model) else Log.w("RealTimeRemote", "Parallel snapshot could not be parsed")
            }
        }

        val database = Firebase.database
    val myRef = database.getReference("dollar").child(DollarTag.PARALLEL.tag)
    Log.d("RealTimeRemote", "Listening ref: ${myRef.toString()}")
        myRef.addListenerForSingleValueEvent(callback)
        myRef.addValueEventListener(callback)

        awaitClose {
            myRef.removeEventListener(callback)
        }
    }

}

private fun DataSnapshot.toDollarModel(type: TYPE): DollarModel? {
    return try {
        val obj = this.getValue(DollarModel::class.java)
        if (obj != null) {
            obj.copy(type = type)
        } else {
            when (val v = this.value) {
                is Map<*, *> -> {
                    val purchase = v["purchasePrice"]?.toString()
                    val sales = v["salesPrice"]?.toString()
                    if (purchase != null || sales != null) {
                        DollarModel(type = type, purchasePrice = purchase, salesPrice = sales)
                    } else null
                }
                is Number -> DollarModel(type = type, purchasePrice = v.toString(), salesPrice = v.toString())
                is String -> DollarModel(type = type, purchasePrice = v, salesPrice = v)
                else -> null
            }
        }
    } catch (_: Exception) {
        null
    }
}

fun RealTimeRemoteDataSource.observeValue(tag: DollarTag): Flow<String> = callbackFlow {
    val database = Firebase.database
    val ref = database.getReference("dollar").child(tag.tag)
    val callback = object : ValueEventListener {
        override fun onCancelled(error: DatabaseError) {
            Log.e("RealTimeRemote", "${tag.tag} cancelled: ${error.message}")
            close(error.toException())
        }

        override fun onDataChange(snapshot: DataSnapshot) {
            val v = snapshot.getValue(String::class.java) ?: snapshot.value?.toString()
            Log.d("RealTimeRemote", "${tag.tag} simple snapshot: ${snapshot.value} -> parsed=$v")
            if (v != null) trySend(v)
        }
    }
    ref.addListenerForSingleValueEvent(callback)
    ref.addValueEventListener(callback)
    awaitClose { ref.removeEventListener(callback) }
}