package com.george.carsx.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.george.carsx.models.Cars
import com.george.carsx.models.Purchase
import com.george.carsx.navigation.ROUTE_DASH
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream

class ProductViewModel: ViewModel(){
    val cloudinaryurl="https://api.cloudinary.com/v1_1/dwuda6wfw/image/upload"
    val uploadPreset="cars_upload"

    fun uploadCar(imageUri: Uri?, carname: String, carcategory: String,
                      carprice: String, carquantity: String, cardescription: String,
                      transmission: String, fuelType: String,
                      context: Context, navController: NavController, onComplete: (Boolean) -> Unit) {
        if (carname.isBlank() || carcategory.isBlank() || carprice.isBlank() ||
            carquantity.isBlank() || cardescription.isBlank() || transmission.isBlank() || fuelType.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        if (imageUri == null) {
            Toast.makeText(context, "Please select an image", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val uploadedImageUrl = uploadtocloudinary(context, imageUri)
                val db = FirebaseFirestore.getInstance()
                val ref = db.collection("Cars").document()
                val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                val cardata = mapOf(
                    "id" to ref.id,
                    "carname" to carname,
                    "carcategory" to carcategory,
                    "carprice" to carprice,
                    "carquantity" to carquantity,
                    "cardescription" to cardescription,
                    "imageurl" to uploadedImageUrl,
                    "userId" to userId,
                    "transmission" to transmission,
                    "fuelType" to fuelType
                )
                ref.set(cardata).await()
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Car Uploaded Successfully",
                        Toast.LENGTH_LONG).show()
                    onComplete(true)
                    navController.navigate(ROUTE_DASH)
                }
            }
            catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to Save Car: ${e.message}",
                        Toast.LENGTH_LONG).show()
                    onComplete(false)
                }
            }
        }
    }

    fun uploadtocloudinary(context: Context, uri: Uri): String {
        val contentResolver=context.contentResolver
        val inputStream: InputStream?=contentResolver.openInputStream(uri)
        val fileByte = inputStream?.readBytes() ?:throw Exception("Failed to read image")
        val requestBody= MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file","image.jpg",
                fileByte.toRequestBody("image/*".toMediaTypeOrNull()))
            .addFormDataPart("upload_preset",uploadPreset)
            .build()
        val request =Request.Builder().url(cloudinaryurl).post(requestBody).build()
        val response= OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Upload failed")
        val responseBody=response.body?.string()
        val secureUrl= Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody ?: "")?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image url")
    }

    private val _cars = mutableStateListOf<Cars>()
    val cars: List<Cars> = _cars

    fun fetchCars(context: Context){
        val db = FirebaseFirestore.getInstance()
        db.collection("Cars").get().addOnSuccessListener { snapshot ->
            _cars.clear()
            for (data in snapshot.documents){
                val item = data.toObject(Cars::class.java)
                item?.let {
                    it.id = data.id
                    _cars.add(it)
                }
            }
        }.addOnFailureListener {
            Toast.makeText(context,"Failed to load car",Toast.LENGTH_LONG)
                .show()
        }
    }

    fun deleteCar(productId: String, context: Context, navController: NavController){
        val db = FirebaseFirestore.getInstance()
        db.collection("Cars").document(productId).delete().addOnSuccessListener {
            _cars.removeAll { it.id == productId }
            Toast.makeText(context, "Car deleted successfully", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }.addOnFailureListener {
            Toast.makeText(context,"Failed to delete car",Toast.LENGTH_LONG).show()
        }
    }

    fun getCarById(carId: String, onResult: (Cars?) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("Cars").document(carId).get().addOnSuccessListener { snapshot ->
            val car = snapshot.toObject(Cars::class.java)
            onResult(car)
        }.addOnFailureListener {
            onResult(null)
        }
    }

    fun updateCar(carId: String,
                       carname: String,
                       carcategory: String,
                       imageUri: Uri?,
                       carprice: String,
                       carquantity: String,
                       cardescription: String,
                       transmission: String,
                       fuelType: String,
                       context: Context,
                       navController: NavController,
                       onComplete: (Boolean) -> Unit = {}){
        if (carname.isBlank() || carcategory.isBlank() || carprice.isBlank() ||
            carquantity.isBlank() || cardescription.isBlank() || transmission.isBlank() || fuelType.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        viewModelScope.launch (Dispatchers.IO){
            try {
                val uploadedImageUrl = imageUri?.let { uploadtocloudinary(context, it) }
                val updateData = mutableMapOf<String, Any?>(
                    "id" to carId,
                    "carname" to carname,
                    "carcategory" to carcategory,
                    "carprice" to carprice,
                    "carquantity" to carquantity,
                    "cardescription" to cardescription,
                    "transmission" to transmission,
                    "fuelType" to fuelType,
                    "userId" to (FirebaseAuth.getInstance().currentUser?.uid ?: "")
                )

                if (uploadedImageUrl != null) {
                    updateData["imageurl"] = uploadedImageUrl
                }

                val db = FirebaseFirestore.getInstance()
                db.collection("Cars").document(carId).update(updateData).await()
                withContext(Dispatchers.Main){
                    fetchCars(context)
                    Toast.makeText(context,"Car Updated Successfully",
                        Toast.LENGTH_LONG).show()
                    onComplete(true)
                    navController.navigate(ROUTE_DASH)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to Update Car: ${e.message}", Toast.LENGTH_LONG).show()
                    onComplete(false)
                }
            }
        }
    }

    fun updateProfilePicture(imageUri: Uri, context: Context, onComplete: (String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val uploadedImageUrl = uploadtocloudinary(context, imageUri)
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("Users").document(userId).update("profileImageUrl", uploadedImageUrl).await()
                    withContext(Dispatchers.Main) {
                        onComplete(uploadedImageUrl)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onComplete(null)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to update profile picture: ${e.message}", Toast.LENGTH_SHORT).show()
                    onComplete(null)
                }
            }
        }
    }

    fun updateUserProfile(jina: String, context: Context, onComplete: (Boolean) -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("Users").document(userId).update("jina", jina).await()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    onComplete(true)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    onComplete(false)
                }
            }
        }
    }

    fun purchaseCar(car: Cars, totalPrice: String, context: Context, navController: NavController) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(context, "Please login to purchase", Toast.LENGTH_SHORT).show()
            return
        }

        val db = FirebaseFirestore.getInstance()
        val purchaseData = mapOf(
            "carId" to car.id,
            "carName" to car.carname,
            "carPrice" to totalPrice,
            "imageUrl" to car.imageurl,
            "userId" to userId,
            "purchaseDate" to System.currentTimeMillis()
        )

        db.collection("Purchases").add(purchaseData).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Purchase successful!", Toast.LENGTH_SHORT).show()
                navController.navigate(ROUTE_DASH)
            } else {
                Toast.makeText(context, "Purchase failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val _purchases = mutableStateListOf<Purchase>()
    val purchases: List<Purchase> = _purchases

    fun fetchPurchaseHistory() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection("Purchases").whereEqualTo("userId", userId).get().addOnSuccessListener { snapshot ->
            _purchases.clear()
            for (data in snapshot.documents) {
                val item = data.toObject(Purchase::class.java)
                item?.let {
                    it.id = data.id
                    _purchases.add(it)
                }
            }
        }
    }

    private val _favoriteCarIds = mutableStateListOf<String>()
    val favoriteCarIds: List<String> = _favoriteCarIds

    fun fetchFavorites() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection("Favorites").whereEqualTo("userId", userId).get().addOnSuccessListener { snapshot ->
            _favoriteCarIds.clear()
            for (data in snapshot.documents) {
                data.getString("carId")?.let { _favoriteCarIds.add(it) }
            }
        }
    }

    fun toggleFavorite(carId: String, context: Context) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(context, "Please login to favorite", Toast.LENGTH_SHORT).show()
            return
        }

        val db = FirebaseFirestore.getInstance()
        if (_favoriteCarIds.contains(carId)) {
            // Remove from favorites
            db.collection("Favorites")
                .whereEqualTo("userId", userId)
                .whereEqualTo("carId", carId)
                .get()
                .addOnSuccessListener { snapshot ->
                    for (doc in snapshot.documents) {
                        doc.reference.delete()
                    }
                    _favoriteCarIds.remove(carId)
                    Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Add to favorites
            val favoriteData = mapOf(
                "userId" to userId,
                "carId" to carId
            )
            db.collection("Favorites").add(favoriteData).addOnSuccessListener {
                _favoriteCarIds.add(carId)
                Toast.makeText(context, "Added to favorites", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun isFavorite(carId: String): Boolean {
        return _favoriteCarIds.contains(carId)
    }
}
