package com.example.iphoneviiiage.viewmodel

import androidx.lifecycle.ViewModel
import com.example.iphoneviiiage.data.iPhoneRepository
import com.example.iphoneviiiage.model.PhoneItem
import com.example.iphoneviiiage.model.SaleTransaction
import com.example.iphoneviiiage.model.User
import kotlinx.coroutines.flow.StateFlow

class iPhoneViewModel : ViewModel() {
    val currentUser: StateFlow<User> = iPhoneRepository.currentUser
    val phones: StateFlow<List<PhoneItem>> = iPhoneRepository.phones
    val sales: StateFlow<List<SaleTransaction>> = iPhoneRepository.sales

    fun addPhone(name: String, storage: String, buyingPrice: Double, sellingPrice: Double, quantity: Int, condition: String, imageUrl: String) {
        val phone = PhoneItem(
            name = name,
            storage = storage,
            buyingPrice = buyingPrice,
            sellingPrice = sellingPrice,
            quantity = quantity,
            condition = condition,
            imageUrl = imageUrl
        )
        iPhoneRepository.addPhone(phone)
    }

    fun updatePhone(phone: PhoneItem) {
        iPhoneRepository.updatePhone(phone)
    }

    fun deletePhone(id: String) {
        iPhoneRepository.deletePhone(id)
    }

    fun recordSale(phoneId: String, quantity: Int, customer: String) {
        iPhoneRepository.recordSale(phoneId, quantity, customer)
    }

    fun updateUser(name: String, email: String) {
        iPhoneRepository.updateUser(name, email)
    }

    fun login(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        iPhoneRepository.loginWithFirebase(email, pass, onResult)
    }

    fun register(name: String, email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        iPhoneRepository.registerWithFirebase(name, email, pass, onResult)
    }

    fun logout() {
        iPhoneRepository.logout()
    }
}
