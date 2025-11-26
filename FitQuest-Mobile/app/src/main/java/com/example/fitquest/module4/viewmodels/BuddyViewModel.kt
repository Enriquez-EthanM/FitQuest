package com.example.fitquest.module4.viewmodels

import androidx.lifecycle.ViewModel

class BuddyViewModel : ViewModel() {
    val buddies = mutableListOf<String>()
    val buddyRequests = mutableListOf<String>()

    fun addBuddy(buddyId: String) {
        if (!buddies.contains(buddyId)) {
            buddies.add(buddyId)
        }
    }

    fun cancelBuddy(buddyId: String) {
        buddies.remove(buddyId)
    }

    fun acceptBuddy(buddyId: String) {
        if (buddyRequests.contains(buddyId)) {
            buddyRequests.remove(buddyId)
            buddies.add(buddyId)
        }
    }

    fun declineBuddy(buddyId: String) {
        buddyRequests.remove(buddyId)
    }
}