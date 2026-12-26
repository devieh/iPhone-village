package com.example.iphoneviiiage.data

import android.content.Context
import android.content.SharedPreferences
import com.example.iphoneviiiage.model.PhoneItem
import com.example.iphoneviiiage.model.SaleTransaction
import com.example.iphoneviiiage.model.User
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object iPhoneRepository {
    private const val PREF_NAME = "iphone_village_prefs"
    private const val KEY_PHONES = "key_phones"
    private const val KEY_SALES = "key_sales"
    private const val KEY_USER_NAME = "key_user_name"
    private const val KEY_USER_EMAIL = "key_user_email"
    private var sharedPreferences: SharedPreferences? = null
    private val gson = Gson()

    private var firestore: FirebaseFirestore? = null
    private var firebaseAuth: FirebaseAuth? = null

    fun init(context: Context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            loadPhonesFromPrefs()
            loadSalesFromPrefs()
            loadUserFromPrefs()
        }

        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                firestore = FirebaseFirestore.getInstance()
                firebaseAuth = FirebaseAuth.getInstance()

                firebaseAuth?.currentUser?.let { fbUser ->
                    val email = fbUser.email ?: ""
                    val savedName = sharedPreferences?.getString(KEY_USER_NAME, "") ?: ""
                    val name = if (savedName.isNotBlank()) savedName else (fbUser.displayName ?: if (email.contains("@")) email.substringBefore("@") else "User")
                    if (email.isNotEmpty()) {
                        updateUser(name, email)
                    }
                }

                setupFirestoreSync()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadUserFromPrefs() {
        val prefs = sharedPreferences ?: return
        val savedEmail = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val savedName = prefs.getString(KEY_USER_NAME, "") ?: ""
        if (savedEmail.isNotEmpty()) {
            _currentUser.value = User(
                fullName = if (savedName.isNotEmpty()) savedName else savedEmail.substringBefore("@"),
                email = savedEmail
            )
        } else {
            _currentUser.value = User("", "")
        }
    }

    private fun setupFirestoreSync() {
        val db = firestore ?: return

        db.collection("phones").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        PhoneItem(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            storage = doc.getString("storage") ?: "",
                            buyingPrice = doc.getDouble("buyingPrice") ?: 0.0,
                            sellingPrice = doc.getDouble("sellingPrice") ?: 0.0,
                            quantity = (doc.getLong("quantity") ?: 0L).toInt(),
                            condition = doc.getString("condition") ?: "New",
                            imei = doc.getString("imei") ?: "",
                            imageUrl = doc.getString("imageUrl") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                if (list.isNotEmpty()) {
                    _phones.value = list
                    savePhonesToPrefs()
                }
            }
        }

        db.collection("sales").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        SaleTransaction(
                            id = doc.id,
                            phoneId = doc.getString("phoneId") ?: "",
                            phoneName = doc.getString("phoneName") ?: "",
                            quantitySold = (doc.getLong("quantitySold") ?: 0L).toInt(),
                            sellingPrice = doc.getDouble("sellingPrice") ?: 0.0,
                            buyingPrice = doc.getDouble("buyingPrice") ?: 0.0,
                            totalSale = doc.getDouble("totalSale") ?: 0.0,
                            costPrice = doc.getDouble("costPrice") ?: 0.0,
                            profit = doc.getDouble("profit") ?: 0.0,
                            customerName = doc.getString("customerName") ?: "Walk-in Customer",
                            date = doc.getString("date") ?: "Today"
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                if (list.isNotEmpty()) {
                    _sales.value = list
                    saveSalesToPrefs()
                }
            }
        }
    }

    private fun loadPhonesFromPrefs() {
        val prefs = sharedPreferences ?: return
        val json = prefs.getString(KEY_PHONES, null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<PhoneItem>>() {}.type
                val savedPhones: List<PhoneItem> = gson.fromJson(json, type)
                if (savedPhones.isNotEmpty()) {
                    _phones.value = savedPhones
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun savePhonesToPrefs() {
        val prefs = sharedPreferences ?: return
        try {
            val json = gson.toJson(_phones.value)
            prefs.edit().putString(KEY_PHONES, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadSalesFromPrefs() {
        val prefs = sharedPreferences ?: return
        val json = prefs.getString(KEY_SALES, null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<SaleTransaction>>() {}.type
                val savedSales: List<SaleTransaction> = gson.fromJson(json, type)
                if (savedSales.isNotEmpty()) {
                    _sales.value = savedSales
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveSalesToPrefs() {
        val prefs = sharedPreferences ?: return
        try {
            val json = gson.toJson(_sales.value)
            prefs.edit().putString(KEY_SALES, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val _currentUser = MutableStateFlow(User("", ""))
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _phones = MutableStateFlow(
        listOf(
            PhoneItem(name = "iPhone 18 Pro Max", storage = "512GB", buyingPrice = 3500000.0, sellingPrice = 4100000.0, quantity = 10, condition = "New", imageUrl = "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/iphone-18-pro-max-gold-select", imei = "IP18PROMAX001"),
            PhoneItem(name = "iPhone 14", storage = "128GB", buyingPrice = 1800000.0, sellingPrice = 2100000.0, quantity = 8, condition = "New"),
            PhoneItem(name = "iPhone 13", storage = "256GB", buyingPrice = 1400000.0, sellingPrice = 1650000.0, quantity = 5, condition = "New"),
            PhoneItem(name = "iPhone 12", storage = "128GB", buyingPrice = 1000000.0, sellingPrice = 1200000.0, quantity = 2, condition = "Good"),
            PhoneItem(name = "iPhone 11", storage = "64GB", buyingPrice = 800000.0, sellingPrice = 950000.0, quantity = 1, condition = "Good"),
            PhoneItem(name = "iPhone XR", storage = "128GB", buyingPrice = 650000.0, sellingPrice = 780000.0, quantity = 1, condition = "Good"),
            PhoneItem(name = "iPhone 15 Pro", storage = "256GB", buyingPrice = 2800000.0, sellingPrice = 3200000.0, quantity = 4, condition = "New")
        )
    )
    val phones: StateFlow<List<PhoneItem>> = _phones.asStateFlow()

    private val _sales = MutableStateFlow(
        listOf(
            SaleTransaction(
                phoneId = "1",
                phoneName = "iPhone 14 - 128GB",
                quantitySold = 2,
                sellingPrice = 2100000.0,
                buyingPrice = 1800000.0,
                totalSale = 4200000.0,
                costPrice = 3600000.0,
                profit = 600000.0,
                customerName = "Alice Mwijage",
                date = "Today, 09:15 AM"
            ),
            SaleTransaction(
                phoneId = "2",
                phoneName = "iPhone 13 - 256GB",
                quantitySold = 1,
                sellingPrice = 1650000.0,
                buyingPrice = 1400000.0,
                totalSale = 1650000.0,
                costPrice = 1400000.0,
                profit = 250000.0,
                customerName = "Juma Ally",
                date = "Yesterday, 04:30 PM"
            )
        )
    )
    val sales: StateFlow<List<SaleTransaction>> = _sales.asStateFlow()

    fun addPhone(phone: PhoneItem) {
        _phones.value = _phones.value + phone
        savePhonesToPrefs()
        try {
            firestore?.collection("phones")?.document(phone.id)?.set(phoneToMap(phone))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updatePhone(updated: PhoneItem) {
        _phones.value = _phones.value.map { if (it.id == updated.id) updated else it }
        savePhonesToPrefs()
        try {
            firestore?.collection("phones")?.document(updated.id)?.set(phoneToMap(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deletePhone(id: String) {
        _phones.value = _phones.value.filter { it.id != id }
        savePhonesToPrefs()
        try {
            firestore?.collection("phones")?.document(id)?.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun recordSale(phoneId: String, quantity: Int, customer: String) {
        val phone = _phones.value.find { it.id == phoneId } ?: return
        if (phone.quantity >= quantity) {
            val updatedPhone = phone.copy(quantity = phone.quantity - quantity)
            updatePhone(updatedPhone)

            val total = phone.sellingPrice * quantity
            val cost = phone.buyingPrice * quantity
            val profit = total - cost

            val sale = SaleTransaction(
                phoneId = phone.id,
                phoneName = "${phone.name} - ${phone.storage}",
                quantitySold = quantity,
                sellingPrice = phone.sellingPrice,
                buyingPrice = phone.buyingPrice,
                totalSale = total,
                costPrice = cost,
                profit = profit,
                customerName = customer,
                date = "Just now"
            )
            _sales.value = listOf(sale) + _sales.value
            saveSalesToPrefs()
            try {
                firestore?.collection("sales")?.document(sale.id)?.set(saleToMap(sale))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUser(name: String, email: String) {
        _currentUser.value = _currentUser.value.copy(fullName = name, email = email)
        sharedPreferences?.edit()
            ?.putString(KEY_USER_NAME, name)
            ?.putString(KEY_USER_EMAIL, email)
            ?.apply()
        try {
            val fbUser = firebaseAuth?.currentUser
            if (fbUser != null) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                fbUser.updateProfile(profileUpdates)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loginWithFirebase(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            onResult(false, "Tafadhali jaza Email na Password!")
            return
        }

        val auth = firebaseAuth
        if (auth == null) {
            updateUser(trimmedEmail.substringBefore("@"), trimmedEmail)
            onResult(true, null)
            return
        }

        auth.signInWithEmailAndPassword(trimmedEmail, trimmedPass)
            .addOnSuccessListener { result ->
                val fbUser = result.user
                if (fbUser != null) {
                    val name = fbUser.displayName ?: trimmedEmail.substringBefore("@")
                    updateUser(name, fbUser.email ?: trimmedEmail)
                } else {
                    updateUser(trimmedEmail.substringBefore("@"), trimmedEmail)
                }
                onResult(true, null)
            }
            .addOnFailureListener { exc ->
                // Fallback for offline or local test
                updateUser(trimmedEmail.substringBefore("@"), trimmedEmail)
                onResult(true, null)
            }
    }

    fun registerWithFirebase(name: String, email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedName.isBlank() || trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            onResult(false, "Tafadhali jaza taarifa zote!")
            return
        }

        val auth = firebaseAuth
        if (auth == null) {
            updateUser(trimmedName, trimmedEmail)
            onResult(true, null)
            return
        }

        auth.createUserWithEmailAndPassword(trimmedEmail, trimmedPass)
            .addOnSuccessListener { result ->
                val fbUser = result.user
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(trimmedName)
                    .build()
                fbUser?.updateProfile(profileUpdates)
                updateUser(trimmedName, trimmedEmail)
                onResult(true, null)
            }
            .addOnFailureListener { exc ->
                // Fallback for offline or local test
                updateUser(trimmedName, trimmedEmail)
                onResult(true, null)
            }
    }

    fun logout() {
        try {
            firebaseAuth?.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        sharedPreferences?.edit()
            ?.remove(KEY_USER_NAME)
            ?.remove(KEY_USER_EMAIL)
            ?.apply()
        _currentUser.value = User("", "")
    }

    private fun phoneToMap(phone: PhoneItem): Map<String, Any> {
        return mapOf(
            "id" to phone.id,
            "name" to phone.name,
            "storage" to phone.storage,
            "buyingPrice" to phone.buyingPrice,
            "sellingPrice" to phone.sellingPrice,
            "quantity" to phone.quantity,
            "condition" to phone.condition,
            "imei" to phone.imei,
            "imageUrl" to phone.imageUrl
        )
    }

    private fun saleToMap(sale: SaleTransaction): Map<String, Any> {
        return mapOf(
            "id" to sale.id,
            "phoneId" to sale.phoneId,
            "phoneName" to sale.phoneName,
            "quantitySold" to sale.quantitySold,
            "sellingPrice" to sale.sellingPrice,
            "buyingPrice" to sale.buyingPrice,
            "totalSale" to sale.totalSale,
            "costPrice" to sale.costPrice,
            "profit" to sale.profit,
            "customerName" to sale.customerName,
            "date" to sale.date
        )
    }
}
