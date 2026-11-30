package com.example.code

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

/**
 * Stores all users (admin, entrants, campsite owner) in FireBase, and allows retrieval, update,
 * addition, and deletion functionalities
 *
 * Outstanding Issues: N/A
 */
class UserDB {
    private val db = Firebase.firestore
    private val usersRef = db.collection("users")

    private val _users = mutableStateListOf<User>()

    /**
     * Returns local users list
     *
     * @return list of all users
     */
    val users: List<User> // can use this for user sign in, as well as allowing admin to delete profiles
        get() = _users

    /**
     * Adds a user to the database
     *
     * Validates entries before adding to database
     *
     * @param name name of the user
     * @param email email of the user
     * @param phoneNum phone number of the user
     * @param role the role of the user (entrant, campsite owner, or admin)
     * @param deviceID this phone's Android ID, so the new user is linked right away
     * @return the new user's ID, or null if something was invalid
     */
    fun addUser(name: String, email: String, phoneNum: String, role: String, deviceID:String = ""): Int? {
        if (name.isEmpty() || email.isEmpty() || (role != "Campsite Owner" && role != "Entrant") || phoneNum.length != 10) {
            return null
        }
        val newUser = User(name, (0..1000000).random(), email, phoneNum.toLong(), role, deviceID) // is there a better solution for generating user ids?
        usersRef.document(newUser.userID.toString()).set(newUser)
        return newUser.userID
    }

    /**
     * Deletes a user from the database
     *
     * @param user user wanting to delete their profile
     * @return Unit
     */
    fun deleteUser(user: User) {
        usersRef.document(user.userID.toString())
            .delete()
            .addOnSuccessListener {
                _users.removeAll { it.userID == user.userID }
            }
    }

    /**
     * Finds the user linked to this phone
     *
     * @param deviceID this phone's Android ID
     * @return the linked user, or null if this phone isn't linked yet
     */
    fun getUser(deviceID: String): User? {
        val user = _users.filter {it.deviceID == deviceID}
        return user.firstOrNull() // null if no user linked to this device
    }

    /**
     * Updates user's name in the database
     *
     * Validates name before updating database
     *
     * @param user user wanting to update their name
     * @param newName the new name they want to use
     * @return Unit
     */
    fun updateName(user: User, newName: String) {
        if (newName.isNotEmpty()) {
            val updatedProfile =
                User(newName, user.userID, user.email, user.phoneNum, user.role, user.deviceID, user.notificationsEnabled, user.profilePictureId)
            usersRef.document(user.userID.toString()).set(updatedProfile)
        }
    }

    /**
     * Updates user's email in the database
     *
     * Validates email before updating database
     *
     * @param user user wanting to update their email
     * @param newEmail the new email they want to use
     * @return Unit
     */
    fun updateEmail(user: User, newEmail: String) {
        if (newEmail.isNotEmpty()) {
            val updatedProfile =
                User(user.name, user.userID, newEmail, user.phoneNum, user.role, user.deviceID, user.notificationsEnabled, user.profilePictureId)
            usersRef.document(user.userID.toString()).set(updatedProfile)
        }
    }

    /**
     * Updates user's email in the database
     *
     * Validates phone number before updating database
     * @param user user wanting to update their phone number
     * @param newNum the new phone number they want to use
     * @return Unit
     */
    fun updatePhoneNum(user: User, newNum: String) {
        if (newNum.length == 10) {
            val updatedProfile = User(user.name, user.userID, user.email, newNum.toLong(), user.role, user.deviceID, user.notificationsEnabled, user.profilePictureId)
            usersRef.document(user.userID.toString()).set(updatedProfile)
        }
    }

    /**
     * Updates the user's profile picture URL in Firestore.
     *
     * @param user user wanting to update their profile picture
     * @param imageId image URL they want to change to
     */
    fun updateProfilePicture(user: User, imageId: String) {
        usersRef.document(user.userID.toString())
            .update("profilePictureId", imageId)
    }

    /**
     * Links this phone to a user (so they don't need to type ID next time)
     *
     * @param user user to link
     * @param deviceID this phone's Android ID, or "" to unlink
     */
    fun updateDeviceID(user: User, deviceID: String) {
        usersRef.document(user.userID.toString()).update("deviceID", deviceID)
    }

    /**
     * Turns notifications on or off for a user
     *
     * @param user user changing their setting
     * @param enabled true to get notifications, false to opt out
     */

    fun updateNotificationsEnabled(user: User, enabled: Boolean) {
        usersRef.document(user.userID.toString()).update("notificationsEnabled", enabled)
    }

    /**
     * Updates local _users list
     */
    init {
        usersRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            _users.clear()
            snapshot?.documents?.forEach { document ->
                val user = document.toObject(User::class.java)
                if (user != null) {
                    _users.add(user)
                }
            }
        }
    }
}