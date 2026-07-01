package com.george.carsx.data

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.george.carsx.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val _messages = mutableStateListOf<Message>()
    val messages: List<Message> = _messages

    fun sendMessage(receiverId: String, text: String, carId: String) {
        val senderId = auth.currentUser?.uid ?: return
        if (text.isBlank()) return

        val message = Message(
            id = "",
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            timestamp = System.currentTimeMillis(),
            carId = carId
        )

        db.collection("Chats").add(message)
    }

    fun listenForMessages(otherUserId: String, carId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        
        db.collection("Chats")
            .whereIn("senderId", listOf(currentUserId, otherUserId))
            .whereIn("receiverId", listOf(currentUserId, otherUserId))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = mutableListOf<Message>()
                    for (doc in snapshot.documents) {
                        val msg = doc.toObject(Message::class.java)
                        if (msg != null && msg.carId == carId) {
                            msg.id = doc.id
                            list.add(msg)
                        }
                    }
                    _messages.clear()
                    _messages.addAll(list)
                }
            }
    }
}
